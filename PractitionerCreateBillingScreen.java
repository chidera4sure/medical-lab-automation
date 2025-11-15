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
import java.sql.SQLException;

/**
 * Screen for practitioners to create billing records for patients.
 * Allows input of patient ID, amount, and description, and sends an email notification.
 */
public class PractitionerCreateBillingScreen {

    private Stage primaryStage;       // Main application window
    private String practitionerId;    // Logged-in practitioner's ID

    public PractitionerCreateBillingScreen(Stage primaryStage, String practitionerId) {
        this.primaryStage = primaryStage;
        this.practitionerId = practitionerId;
    }

    /**
     * Display the billing creation screen
     */
    public void show() {
        // Root layout
        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // Screen title
        Text title = new Text("Create Billing");
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366"));

        // Input fields
        TextField patientIdField = createTextField("Enter Patient ID");
        TextField amountField = createTextField("Enter Amount");
        TextField descField = createTextField("Enter Description");

        // Message label for feedback/errors
        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");

        // Submit button
        Button submitBtn = new Button("Create Billing");
        applySubmitButtonStyle(submitBtn);
        submitBtn.setOnAction(e -> handleCreateBilling(patientIdField, amountField, descField, messageLabel));

        // Back button
        Button backBtn = new Button("Back");
        applyBackButtonStyle(backBtn);
        backBtn.setOnAction(e -> {
            PractitionerDashboardScreen dashboard = new PractitionerDashboardScreen(primaryStage, practitionerId);
            dashboard.show();
        });

        // Add all nodes to layout
        root.getChildren().addAll(title, patientIdField, amountField, descField, submitBtn, messageLabel, backBtn);

        // Set the scene
        Scene scene = new Scene(root, 500, 450);
        primaryStage.setScene(scene);
    }

    /**
     * Handles creating the billing record in the database and sending email notification
     */
    private void handleCreateBilling(TextField patientIdField, TextField amountField, TextField descField, Label messageLabel) {
        String patientId = patientIdField.getText().trim();
        String amountStr = amountField.getText().trim();
        String description = descField.getText().trim();

        // Validate inputs
        if (patientId.isEmpty() || amountStr.isEmpty() || description.isEmpty()) {
            messageLabel.setText("Please fill all fields.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);

            // Insert billing record
            try (Connection conn = sqlconnector.connect()) {
                String sql = "INSERT INTO billing (patient_id, amount, description) VALUES (?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, patientId);
                ps.setDouble(2, amount);
                ps.setString(3, description);
                ps.executeUpdate();

                // Fetch patient's name and email for notification
                String patientName = "";
                String patientEmail = "";
                PreparedStatement patientPs = conn.prepareStatement("SELECT full_name, email FROM patients WHERE patient_id=?");
                patientPs.setString(1, patientId);
                ResultSet rs = patientPs.executeQuery();
                if (rs.next()) {
                    patientName = rs.getString("full_name");
                    patientEmail = rs.getString("email");
                }

                // Send email notification
                String subject = "New Billing Created";
                String body = "Hello " + patientName + ",\n\nA new billing of ₦" + amount +
                        " has been created for you.\nDescription: " + description + "\n\nThank you!";
                EmailSender.sendEmail(patientEmail, subject, body);

                messageLabel.setStyle("-fx-text-fill: green; -fx-font-size: 14px;");
                messageLabel.setText("Billing created successfully! Email notification sent.");
            }

        } catch (NumberFormatException ex) {
            messageLabel.setText("Amount must be a valid number.");
        } catch (SQLException ex) {
            messageLabel.setText("Error creating billing: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /**
     * Utility method to create a styled TextField
     */
    private TextField createTextField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(300);
        return tf;
    }

    /**
     * Apply consistent style to submit button
     */
    private void applySubmitButtonStyle(Button btn) {
        btn.setStyle("-fx-background-color: #003366; -fx-text-fill: white; -fx-font-weight: bold;"
                + " -fx-padding: 10 25 10 25; -fx-background-radius: 10;");
    }

    /**
     * Apply consistent style to back button
     */
    private void applyBackButtonStyle(Button btn) {
        btn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; -fx-border-color: #003366;"
                + " -fx-padding: 8 20 8 20; -fx-background-radius: 10;");
    }
}
