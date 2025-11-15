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

/**
 * Screen for practitioners to manage appointments.
 * Allows accepting, declining, and rescheduling appointments.
 */
public class PractitionerManageAppointmentsScreen {

    private final Stage primaryStage; // Main application window
    private final String practitionerId; // Logged-in practitioner ID
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"); // Date-time format

    public PractitionerManageAppointmentsScreen(Stage primaryStage, String practitionerId) {
        this.primaryStage = primaryStage;
        this.practitionerId = practitionerId;
    }

    /**
     * Display the manage appointments screen
     */
    public void show() {
        // Root layout
        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // Title
        Text title = new Text("Manage Appointments");
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366"));

        // List view to show appointments
        ListView<AppointmentItem> listView = new ListView<>();
        listView.setPrefHeight(300);

        ObservableList<AppointmentItem> appointments = FXCollections.observableArrayList();

        // Fetch appointments from database
        try (Connection conn = sqlconnector.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT a.appointment_id, a.patient_id, a.date_time, a.status, p.full_name, p.email " +
                             "FROM appointment a JOIN patients p ON a.patient_id = p.patient_id " +
                             "WHERE a.practitioner_id=?")) {

            ps.setString(1, practitionerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                appointments.add(new AppointmentItem(
                        rs.getInt("appointment_id"),
                        rs.getString("patient_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("status"),
                        rs.getTimestamp("date_time").toLocalDateTime()
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        listView.setItems(appointments);

        // Action buttons
        Button acceptBtn = new Button("Accept");
        Button declineBtn = new Button("Decline");
        Button rescheduleBtn = new Button("Reschedule");
        Button backBtn = new Button("Back");

        // Style buttons
        acceptBtn.setStyle("-fx-background-color: #003366; -fx-text-fill: white; -fx-padding: 8 20 8 20; -fx-background-radius: 10;");
        declineBtn.setStyle("-fx-background-color: #cc0000; -fx-text-fill: white; -fx-padding: 8 20 8 20; -fx-background-radius: 10;");
        rescheduleBtn.setStyle("-fx-background-color: #3366cc; -fx-text-fill: white; -fx-padding: 8 20 8 20; -fx-background-radius: 10;");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; -fx-border-color: #003366; -fx-padding: 8 20 8 20; -fx-background-radius: 10;");

        // Message label for feedback
        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: green; -fx-font-size: 14px;");

        // Button actions
        acceptBtn.setOnAction(e -> handleAction(listView, "Accepted", messageLabel));
        declineBtn.setOnAction(e -> handleAction(listView, "Declined", messageLabel));
        rescheduleBtn.setOnAction(e -> handleReschedule(listView, messageLabel));
        backBtn.setOnAction(e -> {
            PractitionerDashboardScreen dashboard = new PractitionerDashboardScreen(primaryStage, practitionerId);
            dashboard.show();
        });

        // Add components to layout
        root.getChildren().addAll(title, listView, acceptBtn, declineBtn, rescheduleBtn, messageLabel, backBtn);

        Scene scene = new Scene(root, 550, 500);
        primaryStage.setScene(scene);
    }

    /**
     * Handle accepting or declining an appointment
     */
    private void handleAction(ListView<AppointmentItem> listView, String status, Label messageLabel) {
        AppointmentItem selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Select an appointment first.");
            return;
        }

        try (Connection conn = sqlconnector.connect()) {
            String sql = "UPDATE appointment SET status=? WHERE appointment_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, selected.getAppointmentId());
            ps.executeUpdate();

            // Send email notification to patient
            String subject = "Appointment " + status;
            String body = "Hello " + selected.getPatientName() + ",\n\nYour appointment has been " +
                    status.toLowerCase() + ".\nScheduled time: " + selected.getDateTime().format(formatter);
            EmailSender.sendEmail(selected.getPatientEmail(), subject, body);

            // Update UI
            selected.setStatus(status);
            listView.refresh();
            messageLabel.setText("Appointment " + status.toLowerCase() + ". Email sent!");
        } catch (Exception ex) {
            messageLabel.setText("Error updating appointment.");
            ex.printStackTrace();
        }
    }

    /**
     * Handle rescheduling an appointment
     */
    private void handleReschedule(ListView<AppointmentItem> listView, Label messageLabel) {
        AppointmentItem selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setText("Select an appointment first.");
            return;
        }

        // Prompt for new date/time
        TextInputDialog dialog = new TextInputDialog(selected.getDateTime().format(formatter));
        dialog.setTitle("Reschedule Appointment");
        dialog.setHeaderText("Enter new date and time (yyyy-MM-dd HH:mm):");
        dialog.setContentText("New Date & Time:");

        dialog.showAndWait().ifPresent(dateTimeStr -> {
            try {
                LocalDateTime newDateTime = LocalDateTime.parse(dateTimeStr, formatter);

                try (Connection conn = sqlconnector.connect()) {
                    String sql = "UPDATE appointment SET date_time=?, status='Rescheduled' WHERE appointment_id=?";
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setTimestamp(1, java.sql.Timestamp.valueOf(newDateTime));
                    ps.setInt(2, selected.getAppointmentId());
                    ps.executeUpdate();

                    // Send email
                    String subject = "Appointment Rescheduled";
                    String body = "Hello " + selected.getPatientName() + ",\n\nYour appointment has been rescheduled to " +
                            newDateTime.format(formatter) + ".";
                    EmailSender.sendEmail(selected.getPatientEmail(), subject, body);

                    // Update UI
                    selected.setDateTime(newDateTime);
                    selected.setStatus("Rescheduled");
                    listView.refresh();
                    messageLabel.setText("Appointment rescheduled. Email sent!");
                }

            } catch (Exception ex) {
                messageLabel.setText("Invalid date/time format.");
                ex.printStackTrace();
            }
        });
    }

    /**
     * Inner class to hold appointment details for the list view
     */
    private static class AppointmentItem {
        private final int appointmentId;
        private final String patientId;
        private final String patientName;
        private final String patientEmail;
        private String status;
        private LocalDateTime dateTime;

        public AppointmentItem(int appointmentId, String patientId, String patientName, String patientEmail, String status, LocalDateTime dateTime) {
            this.appointmentId = appointmentId;
            this.patientId = patientId;
            this.patientName = patientName;
            this.patientEmail = patientEmail;
            this.status = status;
            this.dateTime = dateTime;
        }

        public int getAppointmentId() { return appointmentId; }
        public String getPatientName() { return patientName; }
        public String getPatientEmail() { return patientEmail; }
        public LocalDateTime getDateTime() { return dateTime; }
        public String getStatus() { return status; }

        public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
        public void setStatus(String status) { this.status = status; }

        @Override
        public String toString() {
            return patientName + " | " + dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " | " + status;
        }
    }
}
