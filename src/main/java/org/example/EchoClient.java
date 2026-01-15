package org.example;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class EchoClient {
    private static ObjectOutputStream output;
    private static ObjectInputStream input;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("you need to enter java EchoClient <server-ip> <server-port>");
            return;
        }

        try (Socket socket = new Socket(args[0], Integer.parseInt(args[1]));
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            output = out;
            input = in;

            System.out.println("\n Connected to server successfully.\n");

            while (true) {
                printMenu();
                System.out.print("Choose an option (1-9): ");
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1": // VIEW
                        sendCommand("VIEW");
                        break;

                    case "2": // ADD
                        System.out.print("Enter a value to add to the list: ");
                        String addVal = scanner.nextLine().trim();
                        if (!addVal.matches("-?\\d+")) {
                            System.out.println(" Please enter a valid integer.");
                        } else {
                            sendCommand("ADD " + addVal);
                        }
                        break;

                    case "3": // INSERT
                        System.out.print("Enter the position to insert at (starting from 0): ");
                        String pos = scanner.nextLine().trim();
                        System.out.print("Enter the value to insert: ");
                        String insertVal = scanner.nextLine().trim();
                        if (!pos.matches("\\d+") || !insertVal.matches("-?\\d+")) {
                            System.out.println(" Please enter valid integers for both position and value.");
                        } else {
                            sendCommand("INSERT " + pos + " " + insertVal);
                        }
                        break;

                    case "4": // DELETE
                        System.out.print("Enter the position to delete (starting from 0): ");
                        String delPos = scanner.nextLine().trim();
                        if (!delPos.matches("\\d+")) {
                            System.out.println(" Please enter a valid integer index.");
                        } else {
                            sendCommand("DELETE " + delPos);
                        }
                        break;

                    case "5": // COMMIT
                        sendCommand("COMMIT");
                        //EchoServer.commit();
                        break;

                    case "6": // ROLLBACK
                        sendCommand("ROLLBACK");
                        //EchoServer.rollback();
                        break;

                    case "7": // LOGS
                        sendCommand("LOGS");
                        break;

                    case "8": // HELP
                        sendCommand("HELP");
                        break;

                    case "9": // EXIT
                        sendCommand("EXIT");
                        System.out.println(" Disconnected from server. Goodbye!");
                        return;

                    default:
                        System.out.println(" Invalid option. Please enter a number between 1 and 9.");
                }
            }

        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }

    private static void sendCommand(String command) throws IOException, ClassNotFoundException {
        output.writeObject(new Message(command));
        output.flush();
        Message response = (Message) input.readObject();
        System.out.println(" Server response:\n" + response.getTheMessage() + "\n");
    }

    private static void printMenu() {
        System.out.println("===================================");
        System.out.println(" Available Options:");
        System.out.println("1. VIEW       - View current list");
        System.out.println("2. ADD        - Add a value to the end of the list");
        System.out.println("3. INSERT     - Insert value at specific position");
        System.out.println("4. DELETE     - Delete value at a specific position");
        System.out.println("5. COMMIT     - Save current state to disk");
        System.out.println("6. ROLLBACK   - Revert to last saved state");
        System.out.println("7. LOGS       - View update logs");
        System.out.println("8. HELP       - Show server help");
        System.out.println("9. EXIT       - Disconnect from server");
        System.out.println("===================================");
    }
}
