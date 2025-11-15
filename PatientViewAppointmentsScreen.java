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
import java.time.LocalDateTime;

public class PatientViewAppointmentsScreen {

    private Stage primaryStage; // Reference to main stage
    private String patientId;   // Logged-in patient's ID

    // Constructor
    public PatientViewAppointmentsScreen(Stage primaryStage, String patientId) {
        this.primaryStage = primaryStage;
        this.patientId = patientId;
    }

    /**
     * Show the patient appointments screen
     */
    public void show() {
        VBox root = new VBox(20); // Vertical layout with spacing 20px
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // ========================= TITLE =========================
        Text title = new Text("My Appointments");
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366"));

        // ========================= TABLE SETUP =========================
        TableView<AppointmentEntry> table = new TableView<>();
        table.setPrefWidth(550);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Table columns
        TableColumn<AppointmentEntry, String> practitionerCol = new TableColumn<>("Practitioner");
        practitionerCol.setCellValueFactory(new PropertyValueFactory<>("practitionerName"));

        TableColumn<AppointmentEntry, String> dateTimeCol = new TableColumn<>("Date & Time");
        dateTimeCol.setCellValueFactory(new PropertyValueFactory<>("dateTime"));

        TableColumn<AppointmentEntry, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(practitionerCol, dateTimeCol, statusCol);

        // ========================= FETCH DATA FROM DATABASE =========================
        ObservableList<AppointmentEntry> appointments = FXCollections.observableArrayList();
        try (Connection conn = sqlconnector.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT a.date_time, a.status, p.full_name AS practitioner_name "
                             + "FROM appointment a JOIN practitioner p ON a.practitioner_id = p.practitioner_id "
                             + "WHERE a.patient_id = ?")) {

            ps.setString(1, patientId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                appointments.add(new AppointmentEntry(
                        rs.getString("practitioner_name"),                   // Practitioner name
                        rs.getTimestamp("date_time").toLocalDateTime(),     // Appointment date/time
                        rs.getString("status")                               // Appointment status
                ));
            }
        } catch (Exception e) {
            e.printStackTrace(); // Print exception if database fetch fails
        }

        table.setItems(appointments);

        // ========================= BACK BUTTON =========================
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-background-color: white;"
                + " -fx-text-fill: #003366;"
                + " -fx-border-color: #003366;"
                + " -fx-padding: 8 20 8 20;"
                + " -fx-background-radius: 10;");
        backBtn.setOnAction(e -> {
            PatientDashboardScreen dashboard = new PatientDashboardScreen(primaryStage, patientId);
            dashboard.show();
        });

        // Add all UI elements to root
        root.getChildren().addAll(title, table, backBtn);

        // Set scene
        Scene scene = new Scene(root, 600, 450);
        primaryStage.setScene(scene);
    }

    // ========================= HELPER CLASS =========================
    /**
     * Represents a single appointment entry in the TableView
     */
    public static class AppointmentEntry {

        private final String practitionerName;
        private final String dateTime;
        private final String status;

        public AppointmentEntry(String practitionerName, LocalDateTime dateTime, String status) {
            this.practitionerName = practitionerName;
            this.dateTime = dateTime.toString(); // Convert LocalDateTime to String
            this.status = status;
        }

        // Getters required for TableView PropertyValueFactory
        public String getPractitionerName() {
            return practitionerName;
        }

        public String getDateTime() {
            return dateTime;
        }

        public String getStatus() {
            return status;
        }
    }
}
