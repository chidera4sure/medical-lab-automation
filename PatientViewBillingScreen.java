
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

public class PatientViewBillingScreen {

    private Stage primaryStage; // Reference to main stage
    private String patientId;   // Logged-in patient's ID

    // Constructor
    public PatientViewBillingScreen(Stage primaryStage, String patientId) {
        this.primaryStage = primaryStage;
        this.patientId = patientId;
    }

    /**
     * Display the patient's billing records screen
     */
    public void show() {
        VBox root = new VBox(20); // Vertical layout with spacing 20px
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // ========================= TITLE =========================
        Text title = new Text("My Billing Records");
        title.setFont(Font.font("Arial", 24));
        title.setFill(Color.web("#003366"));

        // ========================= TABLE SETUP =========================
        TableView<BillingEntry> table = new TableView<>();
        table.setPrefWidth(550);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Table columns
        TableColumn<BillingEntry, Double> amountCol = new TableColumn<>("Amount (₦)");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<BillingEntry, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<BillingEntry, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(amountCol, descriptionCol, statusCol);

        // ========================= FETCH DATA FROM DATABASE =========================
        ObservableList<BillingEntry> billingRecords = FXCollections.observableArrayList();
        try (Connection conn = sqlconnector.connect(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM billing WHERE patient_id = ?")) {

            ps.setString(1, patientId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String paidStatus = rs.getBoolean("paid") ? "Paid" : "Not Paid"; // Convert boolean to human-readable
                billingRecords.add(new BillingEntry(
                        rs.getDouble("amount"),
                        rs.getString("description"),
                        paidStatus
                ));
            }
        } catch (Exception e) {
            e.printStackTrace(); // Print exception if database fetch fails
        }

        table.setItems(billingRecords);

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

        // Add all elements to root layout
        root.getChildren().addAll(title, table, backBtn);

        // Set scene
        Scene scene = new Scene(root, 600, 450);
        primaryStage.setScene(scene);
    }

    // ========================= HELPER CLASS =========================
    /**
     * Represents a single billing entry in the TableView
     */
    public static class BillingEntry {

        private final double amount;
        private final String description;
        private final String status;

        public BillingEntry(double amount, String description, String status) {
            this.amount = amount;
            this.description = description;
            this.status = status;
        }

        // Getters required for TableView PropertyValueFactory
        public double getAmount() {
            return amount;
        }

        public String getDescription() {
            return description;
        }

        public String getStatus() {
            return status;
        }
    }
}
