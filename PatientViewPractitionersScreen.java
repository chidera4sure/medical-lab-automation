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
import java.sql.Statement;

public class PatientViewPractitionersScreen {

    private Stage primaryStage;
    private String patientId; // Optional: can be used for future actions like scheduling

    // Constructor
    public PatientViewPractitionersScreen(Stage primaryStage, String patientId) {
        this.primaryStage = primaryStage;
        this.patientId = patientId;
    }

    /**
     * Display the list of available practitioners in a table
     */
    public void show() {
        VBox root = new VBox(20); // Vertical layout with spacing 20px
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // ========================= TITLE =========================
        Text title = new Text("Available Practitioners");
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366"));

        // ========================= TABLE SETUP =========================
        TableView<Practitioner> table = new TableView<>();
        table.setPrefWidth(500);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Table columns
        TableColumn<Practitioner, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("practitionerID"));

        TableColumn<Practitioner, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        TableColumn<Practitioner, String> specialtyCol = new TableColumn<>("Specialty");
        specialtyCol.setCellValueFactory(new PropertyValueFactory<>("specialty"));

        TableColumn<Practitioner, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        table.getColumns().addAll(idCol, nameCol, specialtyCol, emailCol);

        // ========================= FETCH DATA FROM DATABASE =========================
        ObservableList<Practitioner> practitioners = FXCollections.observableArrayList();
        try (Connection conn = sqlconnector.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM practitioner")) {

            while (rs.next()) {
                practitioners.add(new Practitioner(
                        rs.getString("specialty"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        "", // password not needed here
                        rs.getString("practitioner_id")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace(); // Print any database errors
        }

        table.setItems(practitioners);

        // ========================= BACK BUTTON =========================
        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; "
                + "-fx-border-color: #003366; -fx-padding: 8 20 8 20; -fx-background-radius: 10;");
        backBtn.setOnAction(e -> {
            PatientDashboardScreen dashboard = new PatientDashboardScreen(primaryStage, patientId);
            dashboard.show();
        });

        // Add elements to root layout
        root.getChildren().addAll(title, table, backBtn);

        // ========================= SET SCENE =========================
        Scene scene = new Scene(root, 600, 450);
        primaryStage.setScene(scene);
    }
}
