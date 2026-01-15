package org.example;

import java.net.*;
import java.io.*;
import java.util.LinkedList;

/**
 * EchoServer2 acts as a backup server that listens for commands and updates its backup list.
 * It processes commands like ADD, DELETE, and INSERT directly in the main method.
 */
public class EchoServer2 {
    public static final int SERVER_PORT = 8755; // Port for EchoServer2
    private static LinkedList2<Integer> backupList = new LinkedList2<>();

    public static void main(String[] args) {
        try (ServerSocket serverSock = new ServerSocket(SERVER_PORT)) {
            System.out.println("Backup server (EchoServer2) running on port " + SERVER_PORT);

            while (true) {
                Socket sock = serverSock.accept();
                BufferedReader in = new BufferedReader(new InputStreamReader(sock.getInputStream()));
                String command;

                // Listen for commands from EchoServer
                while ((command = in.readLine()) != null) {
                    processCommand(command);
                }

                sock.close();
            }
        } catch (IOException e) {
            System.err.println("Error in EchoServer2: " + e.getMessage());
        }
    }

    public static synchronized void commit() {
        System.out.println(backupList);
        backupList.commit();  // Saves to disk
        System.out.println(backupList);
        System.out.println("Data committed to disk.");
    }

    public static synchronized void rollback() {
        System.out.println(backupList);
        backupList = backupList.rollback();  // Reload from disk
        System.out.println(backupList);
        System.out.println("Rolled back to previous version.");
    }

    /**
     * Process the incoming command and update the backup list accordingly.
     */
    private static void processCommand(String command) {
        try {
            String[] parts = command.trim().split(" ");
            String action = parts[0].toUpperCase();

            switch (action) {
                case "ADD":
                    int value = Integer.parseInt(parts[1]);
                    backupList.add(value);
                    System.out.println("Backup has added");
                    break;

                case "DELETE":
                    int index = Integer.parseInt(parts[1]);
                    if (index >= 0 && index < backupList.size) {
                        backupList.delete(index);
                    }
                    break;

                case "INSERT":
                    System.out.println(backupList);
                    int position = Integer.parseInt(parts[1]);
                    int val = Integer.parseInt(parts[2]);
                    if (position >= 0 && position <= backupList.size) {
                        backupList.insert(position, val);
                    }

                case "COMMIT":
                    EchoServer2.commit();
                    System.out.println("Commited this version");

                case "ROLLBACK":
                    EchoServer2.rollback();
                    System.out.println("Rolled back to last committed version");

                    break;

                default:
                    System.out.println("Unknown command: " + command);
            }

            System.out.println("Backup list after update: " + backupList);

        } catch (Exception e) {
            System.err.println("Failed to process command: " + e.getMessage());
        }
    }
}