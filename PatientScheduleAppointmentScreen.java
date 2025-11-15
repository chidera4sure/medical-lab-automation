import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PatientScheduleAppointmentScreen {

    private Stage primaryStage; // Main JavaFX stage
    private String patientId;   // Current logged-in patient ID
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Constructor
    public PatientScheduleAppointmentScreen(Stage primaryStage, String patientId) {
        this.primaryStage = primaryStage;
        this.patientId = patientId;
    }

    /**
     * Display the schedule appointment screen
     */
    public void show() {
        VBox root = new VBox(20); // Vertical layout with 20px spacing
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // ========================= TITLE =========================
        Text title = new Text("Schedule Appointment");
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366"));

        // ========================= PRACTITIONER DROPDOWN =========================
        ComboBox<Practitioner> practitionerComboBox = new ComboBox<>();
        practitionerComboBox.setPrefWidth(300);

        // Fetch practitioners from database
        ObservableList<Practitioner> practitioners = FXCollections.observableArrayList();
        try (Connection conn = sqlconnector.connect();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM practitioner");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                practitioners.add(new Practitioner(
                        rs.getString("specialty"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        "",
                        rs.getString("practitioner_id")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        practitionerComboBox.setItems(practitioners);
        practitionerComboBox.setPromptText("Select Practitioner");

        // ========================= CENTER TEXT IN DROPDOWN =========================
        practitionerComboBox.setCellFactory(cb -> new ListCell<Practitioner>() {
            @Override
            protected void updateItem(Practitioner item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getFullName() + " (" + item.getSpecialty() + ")");
                    setAlignment(Pos.CENTER);
                }
            }
        });

        practitionerComboBox.setButtonCell(new ListCell<Practitioner>() {
            @Override
            protected void updateItem(Practitioner item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getFullName() + " (" + item.getSpecialty() + ")");
                    setAlignment(Pos.CENTER);
                }
            }
        });

        // ========================= APPOINTMENT DATE & TIME INPUT =========================
        TextField dateTimeField = new TextField();
        dateTimeField.setPromptText("Enter Date & Time (yyyy-MM-dd HH:mm)");
        dateTimeField.setMaxWidth(300);

        // Label to display success or error messages
        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");

        // ========================= SUBMIT BUTTON =========================
        Button submitBtn = new Button("Schedule");
        submitBtn.setStyle("-fx-background-color: #003366; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 10 25 10 25; -fx-background-radius: 10;");

        submitBtn.setOnAction(e -> {
            Practitioner selectedPractitioner = practitionerComboBox.getValue();
            String dateTimeStr = dateTimeField.getText().trim();

            // Check for empty inputs
            if (selectedPractitioner == null || dateTimeStr.isEmpty()) {
                messageLabel.setText("Please select a practitioner and enter date/time.");
                return;
            }

            try {
                // Parse input datetime
                LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, formatter);

                // Insert appointment into database
                try (Connection conn = sqlconnector.connect()) {
                    String sql = "INSERT INTO appointment (patient_id, practitioner_id, date_time) VALUES (?, ?, ?)";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, patientId);
                    ps.setString(2, selectedPractitioner.getPractitionerID());
                    ps.setTimestamp(3, java.sql.Timestamp.valueOf(dateTime));
                    ps.executeUpdate();

                    // Send email notification to practitioner
                    String subject = "Appointment Scheduled";
                    String body = "Your appointment with " + selectedPractitioner.getFullName() +
                            " (" + selectedPractitioner.getSpecialty() + ") has been scheduled for " + dateTimeStr;
                    EmailSender.sendEmail(selectedPractitioner.getEmail(), subject, body);

                    // Display success message
                    messageLabel.setStyle("-fx-text-fill: green; -fx-font-size: 14px;");
                    messageLabel.setText("Appointment scheduled successfully! Email sent.");
                }

            } catch (Exception ex) {
                // Handle invalid datetime input
                messageLabel.setText("Invalid date/time format. Use yyyy-MM-dd HH:mm");
                ex.printStackTrace();
            }
        });

        // ========================= BACK BUTTON =========================
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; "
                + "-fx-border-color: #003366; -fx-padding: 8 20 8 20; -fx-background-radius: 10;");

        backBtn.setOnAction(e -> {
            PatientDashboardScreen dashboard = new PatientDashboardScreen(primaryStage, patientId);
            dashboard.show();
        });

        // Add all elements to the layout
        root.getChildren().addAll(title, practitionerComboBox, dateTimeField, submitBtn, messageLabel, backBtn);

        // Set the scene
        Scene scene = new Scene(root, 500, 450);
        primaryStage.setScene(scene);
    }
}
