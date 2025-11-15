import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Practitioner Dashboard Screen
 * Provides navigation for practitioners to access different features:
 * - View Patients
 * - View Appointments
 * - Manage Appointments
 * - Create Billing
 * - Logout
 */
public class PractitionerDashboardScreen {

    private Stage primaryStage;       // Main application window
    private String practitionerId;    // Logged-in practitioner's ID

    public PractitionerDashboardScreen(Stage primaryStage, String practitionerId) {
        this.primaryStage = primaryStage;
        this.practitionerId = practitionerId;
    }

    /**
     * Display the practitioner dashboard
     */
    public void show() {
        // Root layout with spacing and padding
        VBox root = new VBox(30);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // Title
        Text title = new Text("Practitioner Dashboard");
        title.setFont(Font.font("Arial", 28));
        title.setFill(Color.web("#003366"));

        // Subtitle displaying practitioner ID
        Text subtitle = new Text("Welcome, Dr. " + practitionerId);
        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setFill(Color.web("#003366"));

        // Create buttons for each feature
        Button viewPatientsBtn = new Button("View Patients");
        Button viewAppointmentsBtn = new Button("View Appointments");
        Button manageAppointmentsBtn = new Button("Manage Appointments");
        Button createBillingBtn = new Button("Create Billing");
        Button logoutBtn = new Button("Logout");

        // Apply consistent style to main buttons
        String btnStyle = "-fx-background-color: linear-gradient(to right, #003366, #3366cc);"
                + " -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;"
                + " -fx-padding: 12 30 12 30; -fx-background-radius: 10;";
        viewPatientsBtn.setStyle(btnStyle);
        viewAppointmentsBtn.setStyle(btnStyle);
        manageAppointmentsBtn.setStyle(btnStyle);
        createBillingBtn.setStyle(btnStyle);

        // Logout button has a distinct style
        logoutBtn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; "
                + "-fx-border-color: #003366; -fx-padding: 10 25 10 25; -fx-background-radius: 10;");

        // Button actions - navigate to respective screens
        viewPatientsBtn.setOnAction(e -> {
            PractitionerViewPatientsScreen patientsScreen = new PractitionerViewPatientsScreen(primaryStage, practitionerId);
            patientsScreen.show();
        });

        viewAppointmentsBtn.setOnAction(e -> {
            PractitionerViewAppointmentsScreen appointmentsScreen = new PractitionerViewAppointmentsScreen(primaryStage, practitionerId);
            appointmentsScreen.show();
        });

        manageAppointmentsBtn.setOnAction(e -> {
            PractitionerManageAppointmentsScreen manageScreen = new PractitionerManageAppointmentsScreen(primaryStage, practitionerId);
            manageScreen.show();
        });

        createBillingBtn.setOnAction(e -> {
            PractitionerCreateBillingScreen billingScreen = new PractitionerCreateBillingScreen(primaryStage, practitionerId);
            billingScreen.show();
        });

        logoutBtn.setOnAction(e -> {
            LandingScreen landing = new LandingScreen(primaryStage);
            landing.show();
        });

        // Layout buttons in two horizontal rows
        HBox topRow = new HBox(20, viewPatientsBtn, viewAppointmentsBtn);
        topRow.setAlignment(Pos.CENTER);

        HBox bottomRow = new HBox(20, manageAppointmentsBtn, createBillingBtn);
        bottomRow.setAlignment(Pos.CENTER);

        // Add all elements to root layout
        root.getChildren().addAll(title, subtitle, topRow, bottomRow, logoutBtn);

        // Set scene and show on primary stage
        Scene scene = new Scene(root, 600, 450);
        primaryStage.setScene(scene);
    }
}
