import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;

/**
 * Screen to display all appointments for a specific practitioner.
 */
public class PractitionerViewAppointmentsScreen {

    private Stage primaryStage;        // Main window
    private String practitionerId;     // Logged-in practitioner's ID

    public PractitionerViewAppointmentsScreen(Stage primaryStage, String practitionerId) {
        this.primaryStage = primaryStage;
        this.practitionerId = practitionerId;
    }

    /**
     * Show the practitioner's appointments in a TableView
     */
    public void show() {
        // Root layout
        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // light blue background

        // Title
        Text title = new Text("Appointments");
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366"));

        // TableView setup
        TableView<AppointmentEntry> table = new TableView<>();
        table.setPrefWidth(550);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Table columns
        TableColumn<AppointmentEntry, String> appointmentIdCol = new TableColumn<>("ID");
        appointmentIdCol.setCellValueFactory(new PropertyValueFactory<>("appointmentId"));

        TableColumn<AppointmentEntry, String> patientIdCol = new TableColumn<>("Patient ID");
        patientIdCol.setCellValueFactory(new PropertyValueFactory<>("patientId"));

        TableColumn<AppointmentEntry, String> dateTimeCol = new TableColumn<>("Date & Time");
        dateTimeCol.setCellValueFactory(new PropertyValueFactory<>("dateTime"));

        TableColumn<AppointmentEntry, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(appointmentIdCol, patientIdCol, dateTimeCol, statusCol);

        // Load appointments from database
        ObservableList<AppointmentEntry> appointmentList = FXCollections.observableArrayList();
        try (Connection conn = sqlconnector.connect()) {
            String sql = "SELECT * FROM appointment WHERE practitioner_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, practitionerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("date_time"); // Convert DB timestamp to string
                appointmentList.add(new AppointmentEntry(
                        rs.getInt("appointment_id"),
                        rs.getString("patient_id"),
                        ts.toString(),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace(); // Print DB errors
        }

        table.setItems(appointmentList);

        // Back button to go to dashboard
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; -fx-border-color: #003366; "
                + "-fx-padding: 10 25 10 25; -fx-background-radius: 10;");
        backBtn.setOnAction(e -> {
            PractitionerDashboardScreen dashboard = new PractitionerDashboardScreen(primaryStage, practitionerId);
            dashboard.show();
        });

        // Add components to root
        root.getChildren().addAll(title, table, backBtn);

        Scene scene = new Scene(root, 600, 450);
        primaryStage.setScene(scene);
    }

    /**
     * Inner class to model each table row for an appointment
     */
    public static class AppointmentEntry {
        private final int appointmentId;
        private final String patientId;
        private final String dateTime;
        private final String status;

        public AppointmentEntry(int appointmentId, String patientId, String dateTime, String status) {
            this.appointmentId = appointmentId;
            this.patientId = patientId;
            this.dateTime = dateTime;
            this.status = status;
        }

        public int getAppointmentId() { return appointmentId; }
        public String getPatientId() { return patientId; }
        public String getDateTime() { return dateTime; }
        public String getStatus() { return status; }
    }
}
