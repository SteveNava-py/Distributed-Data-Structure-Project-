package org.example;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.File;
import java.io.FileInputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Marian Zaki (COSC 2454)
 * A simple server class. Accepts client connections and forks
 * EchoThreads to handle the bulk of the work.
 */
public class EchoServer {
    public static final int SERVER_PORT = 8754;
    public static LinkedList1<Integer> list = new LinkedList1<>();  // Shared and static
    private static List<String> clientLogs = new ArrayList<>();
    private static final String SERVER_CONFIG_FILE = "src/server_config.json";
    private static ArrayList<ServerInfo> servers = new ArrayList<>();
    public static final String BACKUP_SERVER_IP = "localhost";
    public static final int BACKUP_SERVER_PORT = 8755;

    public static void main(String[] args) {
        try {
            loadServerConfig();

            ServerSocket serverSock = new ServerSocket(SERVER_PORT);
            System.out.println("Server started on port " + SERVER_PORT + "...");
            for (ServerInfo server : servers) {
                System.out.println(server);
            }

            while (true) {
                Socket sock = serverSock.accept();
                new EchoThread(sock, clientLogs).start();  // No list passed anymore
            }
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private static void loadServerConfig() {
        try (FileInputStream fis = new FileInputStream(SERVER_CONFIG_FILE)) {
            JSONObject config = new JSONObject(new JSONTokener(fis));
            JSONArray serversArray = config.getJSONArray("servers");

            for (int i = 0; i < serversArray.length(); i++) {
                JSONObject serverObj = serversArray.getJSONObject(i);
                String name = serverObj.getString("name");
                String ip = serverObj.getString("ip");
                int port = serverObj.getInt("port");
                servers.add(new ServerInfo(name, port, ip));
            }
        } catch (Exception e) {
            System.err.println("Error loading server config: " + e.getMessage());
        }
    }

    public static synchronized void commit() {
        System.out.println(list);
        list.commit();  // Saves to disk
        System.out.println(list);
        System.out.println("Data committed to disk.");
    }

    public static synchronized void rollback() {
        System.out.println(list);
        list = list.rollback();  // Reload from disk
        System.out.println(list);
        System.out.println("Rolled back to previous version.");
    }

    public static class ServerInfo {
        String name, ip;
        int port;

        public ServerInfo(String name, int port, String ip) {
            this.name = name;
            this.port = port;
            this.ip = ip;
        }

        public String toString() {
            return "Server Info:\nServer Name: " + name +
                    "\nServer Port: " + port +
                    "\nServer IP: " + ip + "\n";
        }
    }
}
