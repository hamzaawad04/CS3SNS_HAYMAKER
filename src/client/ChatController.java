package client;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.IOException;

public class ChatController {

    @FXML private Label userLabel;
    @FXML private TextArea chatArea;
    @FXML private TextField messageField;

    @FXML 
    public void initialize() {
        userLabel.setText("Logged in as: " + ChatClient.getCurrentUsername());

        Thread listenerThread = new Thread(() -> {
            try {
                String incoming;
                while ((incoming = ChatClient.readMessage()) != null) {
                    String line = incoming;
                    Platform.runLater(() -> chatArea.appendText(line + "\n"));
                }
            } catch (IOException e) {
                Platform.runLater(() -> chatArea.appendText("SYSTEM: Disconnected from server.\n"));
            }
        });
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    @FXML
    private void handleSend(ActionEvent event) {
        String text = messageField.getText().trim();
        if (!text.isEmpty()) {
            ChatClient.sendMessage(text);
            messageField.clear();
        }
    }

}
