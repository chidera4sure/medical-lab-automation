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

public class PatientSignUpScreen {

    private Stage primaryStage; // Main stage reference

    // Constructor
    public PatientSignUpScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    /**
     * Show the patient sign-up screen
     */
    public void show() {
        VBox root = new VBox(15); // Vertical layout with spacing 15px
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // ========================= TITLE =========================
        Text title = new Text("Patient Sign Up");
        title.setFont(Font.font("Arial", 26));
        title.setFill(Color.web("#003366"));

        // ========================= INPUT FIELDS =========================
        TextField idField = createTextField("Patient ID");
        TextField nameField = createTextField("Full Name");
        TextField emailField = createTextField("Email");
        PasswordField passwordField = createPasswordField("Password");

        // ========================= BUTTONS =========================
        Button signUpBtn = new Button("Sign Up");
        Button backBtn = new Button("Back");

        // Apply consistent styles
        applyButtonStyle(signUpBtn);
        applyBackButtonStyle(backBtn);

        // ========================= SIGN-UP ACTION =========================
        signUpBtn.setOnAction(e -> {
            String pid = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            // Validate all fields are filled
            if (pid.isEmpty() || name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showAlert("All fields are required!");
                return;
            }

            // Validate email format
            if (!isValidEmail(email)) {
                showAlert("Please enter a valid email address!");
                return;
            }

            try (Connection conn = sqlconnector.connect()) {
                // Insert patient into database (age set to 0 as placeholder)
                String sql = "INSERT INTO patients (patient_id, full_name, age, email, password) VALUES (?, ?, 0, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, pid);
                ps.setString(2, name);
                ps.setString(3, email);
                ps.setString(4, password);
                ps.executeUpdate();

                // Send welcome email to patient
                String subject = "Welcome to Medical Lab System";
                String body = "Dear " + name + ",\n\nWelcome to our Medical Lab System! "
                        + "You can now schedule appointments and view your results online.\n\nThank you!";
                EmailSender.sendEmail(email, subject, body);

                // Show success alert and return to landing screen
                showAlert("Patient registered successfully! A welcome email has been sent.");
                LandingScreen landing = new LandingScreen(primaryStage);
                landing.show();
            } catch (Exception ex) {
                showAlert("Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // ========================= BACK BUTTON ACTION =========================
        backBtn.setOnAction(e -> {
            LandingScreen landing = new LandingScreen(primaryStage);
            landing.show();
        });

        // Add all nodes to layout
        root.getChildren().addAll(title, idField, nameField, emailField, passwordField, signUpBtn, backBtn);

        // Set the scene
        Scene scene = new Scene(root, 500, 450);
        primaryStage.setScene(scene);
    }

    // ========================= HELPER METHODS =========================

    // Creates a styled TextField
    private TextField createTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(300);
        return tf;
    }

    // Creates a styled PasswordField
    private PasswordField createPasswordField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setMaxWidth(300);
        return pf;
    }

    // Applies gradient style for main buttons
    private void applyButtonStyle(Button btn) {
        btn.setStyle("-fx-background-color: linear-gradient(to right, #003366, #3366cc);"
                + "-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25 10 25; -fx-background-radius: 10;");
    }

    // Applies border style for back buttons
    private void applyBackButtonStyle(Button btn) {
        btn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; -fx-border-color: #003366; "
                + "-fx-padding: 10 25 10 25; -fx-background-radius: 10;");
    }

    // Shows a simple alert with given message
    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // ✅ Simple email validation using regex
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }
}
