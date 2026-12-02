
package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;;

public class ClientHandler implements Runnable {

    private final ChatServer server;
    private final Socket socket;
    private volatile PrintWriter output;

    public ClientHandler(ChatServer server, Socket socket) {
        this.server = server;
        this.socket = socket;
    }

    // Handles one users connection
    @Override
    public void run() {
        String username = null;

        try (Socket connection = socket;
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(connection.getOutputStream(), true,
                     StandardCharsets.UTF_8)) {

            output = writer;
            connection.setSoTimeout(30000);
            String authLine = input.readLine();

            if (authLine == null) {
                return;
            }

            if (authLine.startsWith("REGISTER|")) {
                String[] parts = authLine.split("\\|", 3);
                if (parts.length == 3 && parts[1].matches("[A-Za-z0-9_]{1,20}") && DatabaseManager.registerUser(parts[1], parts[2])) {
                    writer.println("REGISTER_OK");
                } else {
                    writer.println("ERROR: Registration failed or username taken");
                }
                return;
            }

            if (!authLine.startsWith("LOGIN|")) {
                writer.println("ERROR: Invalid protocol");
                return;
            }

            String[] parts = authLine.split("\\|", 3);
            if (parts.length != 3 || !DatabaseManager.validateUser(parts[1], parts[2])) {
                writer.println("ERROR: Invalid username or password.");
                return;
            }

            String name = parts[1];
            if (!server.addClient(this, name)) {
                writer.println("ERROR: User is already logged in.");
                return;
            }

            username = name;
            connection.setSoTimeout(0);
            writer.println("LOGIN_OK");
            server.broadcast("SYSTEM: " + username + " joined the chat.");

            long windowStart = System.currentTimeMillis();
            int messageCount = 0;
            String message;

            // Reads messages until the user disconnects
            while ((message = input.readLine()) != null) {
                if (message.equalsIgnoreCase("/quit")) {
                    break;
                }
                if (message.isBlank()) {
                    continue;
                }
                if (message.length() > 500) {
                    writer.println("ERROR: Message too long.");
                    continue;
                }

                // Stops one user from flooding the chat
                long now = System.currentTimeMillis();
                if (now - windowStart >= 5000) {
                    windowStart = now;
                    messageCount = 0;
                }
                messageCount++;
                if (messageCount > 10) {
                    writer.println("ERROR: Too many messages. Slow down.");
                    continue;
                }

                server.broadcast(username + ": " + message);
            }

        } catch (IOException e) {
            System.err.println("Client disconnected: " + e.getMessage());
        } finally {
            if (username != null) {
                server.removeClient(this, username);
            }
        }
    }

    public synchronized void send(String message) {
        if (output != null) {
            output.println(message);
        }
    }
}
