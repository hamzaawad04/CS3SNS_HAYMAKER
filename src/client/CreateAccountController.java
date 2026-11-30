package client;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import server.DatabaseManager;

public class CreateAccountController {

    @FXML private TextField usernameTextField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    @FXML 
    private void handleCreation(ActionEvent event) {
        String username = usernameTextField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty()) {
            statusLabel.setText("Please enter both username and password");
        } else {
            DatabaseManager.registerUser(username, password);
            openLoginWindow(event);
            statusLabel.setText("Successfully registered! You may now login");
        } 
    }

    @FXML 
    private void openLoginWindow(ActionEvent event) {
                try {
            Parent root = FXMLLoader.load(getClass().getResource("UI/login.fxml"));
            Scene scene = new Scene(root);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            scene.setFill(Color.TRANSPARENT);
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error loading login window.");
        }
    }
}
