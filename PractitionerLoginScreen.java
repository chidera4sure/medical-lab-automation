import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * Practitioner Login Screen
 * Allows practitioners to log in using their ID and password.
 */
public class PractitionerLoginScreen {

    private final Stage primaryStage; // Main application window

    public PractitionerLoginScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    /**
     * Display the login screen
     */
    public void show() {
        // Root layout with spacing, padding, and background color
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // Title text
        Text title = new Text("Practitioner Login");
        title.setFont(Font.font("Arial", 26));
        title.setFill(Color.web("#003366"));

        // Practitioner ID input field
        TextField idField = new TextField();
        idField.setPromptText("Practitioner ID");
        idField.setMaxWidth(300);

        // Password input field
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);

        // Buttons
        Button loginBtn = new Button("Login");
        Button backBtn = new Button("Back");

        // Apply custom styles
        applyButtonStyle(loginBtn);
        applyBackButtonStyle(backBtn);

        // Login button action
        loginBtn.setOnAction(e -> {
            String pid = idField.getText().trim();
            String password = passwordField.getText();

            // Check if fields are empty
            if (pid.isEmpty() || password.isEmpty()) {
                showAlert("All fields are required!");
                return;
            }

            // Verify credentials against database
            try (Connection conn = sqlconnector.connect()) {
                String sql = "SELECT * FROM practitioner WHERE practitioner_id=? AND password=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, pid);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    // Open dashboard on successful login
                    PractitionerDashboardScreen dashboard = new PractitionerDashboardScreen(primaryStage, pid);
                    dashboard.show();
                } else {
                    showAlert("Invalid credentials!");
                }
            } catch (Exception ex) {
                showAlert("Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // Back button action returns to landing screen
        backBtn.setOnAction(e -> {
            LandingScreen landing = new LandingScreen(primaryStage);
            landing.show();
        });

        // Add all elements to root layout
        root.getChildren().addAll(title, idField, passwordField, loginBtn, backBtn);

        // Set scene and show
        Scene scene = new Scene(root, 500, 400);
        primaryStage.setScene(scene);
    }

    /**
     * Apply primary button style
     */
    private void applyButtonStyle(Button btn) {
        btn.setStyle("-fx-background-color: linear-gradient(to right, #003366, #3366cc);"
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25 10 25; -fx-background-radius: 10;");
    }

    /**
     * Apply back button style
     */
    private void applyBackButtonStyle(Button btn) {
        btn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; -fx-border-color: #003366; "
                + "-fx-padding: 10 25 10 25; -fx-background-radius: 10;");
    }

    /**
     * Show an alert dialog
     */
    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
