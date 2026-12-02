package client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javax.net.ssl.SSLSocketFactory;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient extends Application {

    private static Socket socket;
    private static BufferedReader in;
    private static PrintWriter out;
    private static String currentUsername;

    public static String SERVER_HOST = "127.0.0.1";
    public static int SERVER_PORT = 5555;
    public static boolean USE_TLS = false;
    
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("UI/login.fxml"));
        Scene scene = new Scene(root);

        scene.setFill(Color.TRANSPARENT);
        stage.initStyle(StageStyle.TRANSPARENT);

        stage.setScene(scene);
        stage.show();
    }

    public void stop() {
        close();
    }

    private static Socket createSocket() throws IOException {
        if (USE_TLS) {
            return SSLSocketFactory.getDefault().createSocket(SERVER_HOST, SERVER_PORT);
        }
        return new Socket(SERVER_HOST, SERVER_PORT);
    }

    public static String register(String username, String password) {
        try (Socket s = createSocket();
            PrintWriter writer = new PrintWriter(s.getOutputStream(), true, StandardCharsets.UTF_8);
            BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8))) {
            
            writer.println("REGISTER|" + username + "|" + password);
            return reader.readLine();
        } catch (IOException e) {
            return "ERROR: Could not connect to server (" + e.getMessage() + ")";
        }
    }

    public static String login(String username, String password) {
        try {
            close();
            socket = createSocket();
            out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));

            out.println("LOGIN|" + username + "|" + password);
            String response = in.readLine();

            if ("LOGIN_OK".equals(response)) {
                currentUsername = username;
                return "LOGIN_OK";
            } else {
                close();
                return response != null ? response : "ERROR: Server closed connection.";
            }
        } catch (IOException e) {
            close();
            return "ERROR: Could not connect to server (" + e.getMessage() + ")";
        }
    }

    public static void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public static String readMessage() throws IOException {
        return in != null ? in.readLine() : null;
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static void close() {
        try {
            if (out != null) out.println("/quit");
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {
        }
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            USE_TLS = !args[0].equalsIgnoreCase("plain");
        }
        if (args.length > 1) {
            SERVER_HOST = args[1];
        }
        if (args.length > 2) {
            SERVER_PORT = Integer.parseInt(args[2]);
        }
        launch(args);
    }
}
