import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PatientLoginScreen {

    private Stage primaryStage; // Reference to the main JavaFX stage

    // Constructor
    public PatientLoginScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    /** 
     * Show the patient login screen 
     */
    public void show() {
        VBox root = new VBox(15); // Vertical layout with 15px spacing
        root.setAlignment(Pos.CENTER); // Center elements vertically and horizontally
        root.setPadding(new Insets(30)); // Padding around edges
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // ========================= TITLE =========================
        Text title = new Text("Patient Login"); // Screen title
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366")); // Dark blue text

        // ========================= INPUT FIELDS =========================
        // Patient ID input
        TextField patientIdField = new TextField();
        patientIdField.setPromptText("Enter Patient ID");
        patientIdField.setMaxWidth(250);

        // Password input
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setMaxWidth(250);

        // Label for displaying login errors
        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");

        // ========================= LOGIN BUTTON =========================
        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: #003366; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 8 20 8 20;");

        // Action when login button is clicked
        loginBtn.setOnAction(e -> {
            String patientId = patientIdField.getText().trim();
            String password = passwordField.getText().trim();

            // Check for empty inputs
            if (patientId.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please enter both Patient ID and password.");
                return;
            }

            // Verify credentials
            if (verifyPatientLogin(patientId, password)) {
                messageLabel.setText(""); // Clear error message
                // Open Patient Dashboard
                PatientDashboardScreen dashboard = new PatientDashboardScreen(primaryStage, patientId);
                dashboard.show();
            } else {
                messageLabel.setText("Invalid Patient ID or password!");
            }
        });

        // ========================= BACK BUTTON =========================
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; "
                + "-fx-border-color: #003366; -fx-padding: 6 15 6 15;");

        // Action to return to landing screen
        backBtn.setOnAction(e -> {
            LandingScreen landing = new LandingScreen(primaryStage);
            landing.show();
        });

        // Add all elements to the layout
        root.getChildren().addAll(title, patientIdField, passwordField, loginBtn, messageLabel, backBtn);

        // ========================= SCENE =========================
        Scene scene = new Scene(root, 400, 400); // Set scene size
        primaryStage.setScene(scene); // Display the scene
    }

    /**
     * Verify patient credentials from the database
     * @param patientId Patient's ID
     * @param password Patient's password
     * @return true if credentials are valid, false otherwise
     */
    private boolean verifyPatientLogin(String patientId, String password) {
        try (Connection conn = sqlconnector.connect()) { // Connect to DB
            String sql = "SELECT * FROM patients WHERE patient_id=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, patientId);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            return rs.next(); // Return true if a matching record exists
        } catch (Exception e) {
            return false; // Return false if any exception occurs
        }
    }
}
