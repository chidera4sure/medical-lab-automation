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
import java.sql.ResultSet;

/**
 * Screen to display all registered patients for the practitioner.
 */
public class PractitionerViewPatientsScreen {

    private Stage primaryStage;        // Main window
    private String practitionerId;     // Logged-in practitioner's ID

    public PractitionerViewPatientsScreen(Stage primaryStage, String practitionerId) {
        this.primaryStage = primaryStage;
        this.practitionerId = practitionerId;
    }

    /**
     * Show all patients in a TableView
     */
    public void show() {
        // Root layout
        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // light blue background

        // Title
        Text title = new Text("Registered Patients");
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366"));

        // TableView setup
        TableView<PatientEntry> table = new TableView<>();
        table.setPrefWidth(550);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Table columns
        TableColumn<PatientEntry, String> idCol = new TableColumn<>("Patient ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("patientId"));

        TableColumn<PatientEntry, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<PatientEntry, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        table.getColumns().addAll(idCol, nameCol, emailCol);

        // Load patient data from database
        ObservableList<PatientEntry> patientList = FXCollections.observableArrayList();
        try (Connection conn = sqlconnector.connect();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM patients")) {

            while (rs.next()) {
                patientList.add(new PatientEntry(
                        rs.getString("patient_id"),
                        rs.getString("full_name"),
                        rs.getString("email")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace(); // Print DB errors
        }

        table.setItems(patientList);

        // Back button to return to dashboard
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; -fx-border-color: #003366; "
                + "-fx-padding: 10 25 10 25; -fx-background-radius: 10;");
        backBtn.setOnAction(e -> {
            PractitionerDashboardScreen dashboard = new PractitionerDashboardScreen(primaryStage, practitionerId);
            dashboard.show();
        });

        // Add components to root layout
        root.getChildren().addAll(title, table, backBtn);

        Scene scene = new Scene(root, 600, 450);
        primaryStage.setScene(scene);
    }

    /**
     * Inner class to model each table row for a patient
     */
    public static class PatientEntry {
        private final String patientId;
        private final String fullName;
        private final String email;

        public PatientEntry(String patientId, String fullName, String email) {
            this.patientId = patientId;
            this.fullName = fullName;
            this.email = email;
        }

        public String getPatientId() { return patientId; }
        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
    }
}
