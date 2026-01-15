package org.example;

import org.json.JSONArray;

import java.io.*;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Handles a single client connection in its own thread.
 */
public class EchoThread extends Thread {
    private final Socket socket;
    private final List<String> clientLogs;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    ArrayList<EchoServer.ServerInfo> servers;

    public EchoThread(Socket socket, List<String> clientLogs) {
        this.socket = socket;
        this.clientLogs = clientLogs;
    }

    public void run() {
        try (ObjectInputStream input = new ObjectInputStream(socket.getInputStream());
             ObjectOutputStream output = new ObjectOutputStream(socket.getOutputStream())) {

            System.out.println("Client connected: " + socket.getInetAddress());

            Message msg;
            do {
                msg = (Message) input.readObject();
                System.out.println("Received command: " + msg.theMessage);
                String response = processCommand(msg.theMessage, socket.getInetAddress().getHostAddress());
                output.writeObject(new Message(response));
            } while (!msg.theMessage.equalsIgnoreCase("EXIT"));

        } catch (Exception e) {
            System.err.println("Client handling error: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException e) {}
        }
    }

    private String processCommand(String command, String clientIP) {
        String[] parts = command.trim().split(" ");
        String timestamp = dateFormat.format(new Date());

        try {
            synchronized (EchoServer.class) {
                switch (parts[0].toUpperCase()) {
                    case "VIEW":
                        return EchoServer.list.toString();

                    case "ADD":
                        if (parts.length < 2) return "Error: Missing value";
                        int addValue = Integer.parseInt(parts[1]);
                        EchoServer.list.add(addValue);
                        sendCommandToBackup(command);
                        logUpdate(clientIP, "ADD: " + addValue, timestamp);
                        return "Added " + addValue;

                    case "INSERT":
                        if (parts.length < 3) return "Error: Missing position or value";
                        int pos = Integer.parseInt(parts[1]);
                        int insertValue = Integer.parseInt(parts[2]);
                        EchoServer.list.insert(pos, insertValue);
                        sendCommandToBackup(command);
                        logUpdate(clientIP, "INSERT: " + pos + " " + insertValue, timestamp);
                        return "Inserted " + insertValue + " at position " + pos;

                    case "DELETE":
                        if (parts.length < 2) return "Error: Missing position";
                        int delPos = Integer.parseInt(parts[1]);
                        EchoServer.list.delete(delPos);
                        sendCommandToBackup(command);
                        logUpdate(clientIP, "DELETE: " + delPos, timestamp);
                        return "Deleted item at position " + delPos;

                    case "COMMIT":
                        EchoServer.commit();
                        sendCommandToBackup(command);
                        return "Changes committed to disk";

                    case "ROLLBACK":
                        EchoServer.rollback();
                        sendCommandToBackup(command);
                        return "Rolled back to last committed version";

                    case "LOGS":
                        return String.join("\n", clientLogs);

                    case "HELP":
                        return getHelpText();

                    case "EXIT":
                        return "Goodbye!";

                    default:
                        return "Unknown command. Type HELP for available commands";
                }
            }
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private void logUpdate(String clientIP, String action, String timestamp) {
        String logEntry = String.format("<%s, %s, %s>", clientIP, action, timestamp);
        clientLogs.add(logEntry);
    }

    public static String getHelpText() {
        return "Available commands:\n" +
                "VIEW - View current list\n" +
                "ADD <value> - Append value to list\n" +
                "INSERT <pos> <value> - Insert value at position\n" +
                "DELETE <pos> - Delete value at position\n" +
                "COMMIT - Save current state to disk\n" +
                "ROLLBACK - Revert to last saved state\n" +
                "LOGS - View update logs\n" +
                "HELP - Show this help\n" +
                "EXIT - Disconnect from server";
    }

    private void sendCommandToBackup(String command) {
        try (Socket backupSocket = new Socket(EchoServer.BACKUP_SERVER_IP, EchoServer.BACKUP_SERVER_PORT);
             PrintWriter out = new PrintWriter(backupSocket.getOutputStream(), true)) {
            out.println(command);  // Send the command to EchoServer2
            System.out.println("Sent command to backup server: " + command);
        } catch (IOException e) {
            System.err.println("Error communicating with EchoServer2: " + e.getMessage());
        }
    }
}
