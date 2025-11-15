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

public class PatientDashboardScreen {

    // ========================= FIELDS =========================
    private final Stage primaryStage; // Reference to main JavaFX stage
    private final String patientId;   // Patient ID for personalized welcome & actions

    // ========================= CONSTRUCTOR =========================
    public PatientDashboardScreen(Stage primaryStage, String patientId) {
        this.primaryStage = primaryStage; // Initialize stage
        this.patientId = patientId;       // Initialize patient ID
    }

    /** Show the patient dashboard */
    public void show() {
        // Main layout container
        VBox root = new VBox(30); // 30px spacing between children
        root.setAlignment(Pos.TOP_CENTER); // Align elements to top-center
        root.setPadding(new Insets(40));   // Padding around container
        root.setStyle("-fx-background-color: #f0f8ff;"); // Light blue background

        // ========================= TITLE =========================
        Text welcome = new Text("Patient Dashboard"); // Main title
        welcome.setFont(Font.font("Arial", 28));
        welcome.setFill(Color.web("#003366"));       // Dark blue color

        Text subtitle = new Text("Welcome, " + patientId); // Subtitle showing patient ID
        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setFill(Color.web("#003366"));

        // ========================= BUTTONS =========================
        Button viewPractitionersBtn = new Button("View Practitioners");
        Button scheduleAppointmentBtn = new Button("Schedule Appointment");
        Button viewAppointmentsBtn = new Button("View Appointments");
        Button viewBillingBtn = new Button("View Billing");
        Button logoutBtn = new Button("Logout");

        // Shared style for main action buttons
        String btnStyle = "-fx-background-color: linear-gradient(to right, #003366, #3366cc);"
                + " -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;"
                + " -fx-padding: 12 30 12 30; -fx-background-radius: 10;";
        viewPractitionersBtn.setStyle(btnStyle);
        scheduleAppointmentBtn.setStyle(btnStyle);
        viewAppointmentsBtn.setStyle(btnStyle);
        viewBillingBtn.setStyle(btnStyle);

        // Logout button has a different style to stand out
        logoutBtn.setStyle("-fx-background-color: white; -fx-text-fill: #003366; "
                + "-fx-border-color: #003366; -fx-padding: 10 25 10 25; -fx-background-radius: 10;");

        // ========================= BUTTON ACTIONS =========================
        viewPractitionersBtn.setOnAction(e -> {
            // Opens the screen to view practitioners
            PatientViewPractitionersScreen practitionersScreen = new PatientViewPractitionersScreen(primaryStage, patientId);
            practitionersScreen.show();
        });

        scheduleAppointmentBtn.setOnAction(e -> {
            // Opens the screen to schedule a new appointment
            PatientScheduleAppointmentScreen scheduleScreen = new PatientScheduleAppointmentScreen(primaryStage, patientId);
            scheduleScreen.show();
        });

        viewAppointmentsBtn.setOnAction(e -> {
            // Opens the screen to view all patient appointments
            PatientViewAppointmentsScreen appointmentsScreen = new PatientViewAppointmentsScreen(primaryStage, patientId);
            appointmentsScreen.show();
        });

        viewBillingBtn.setOnAction(e -> {
            // Opens the screen to view billing records
            PatientViewBillingScreen billingScreen = new PatientViewBillingScreen(primaryStage, patientId);
            billingScreen.show();
        });

        logoutBtn.setOnAction(e -> {
            // Returns to landing screen
            LandingScreen landing = new LandingScreen(primaryStage);
            landing.show();
        });

        // ========================= LAYOUT BUTTONS =========================
        // Top row: View Practitioners + Schedule Appointment
        HBox topRow = new HBox(20, viewPractitionersBtn, scheduleAppointmentBtn);
        topRow.setAlignment(Pos.CENTER);

        // Bottom row: View Appointments + View Billing
        HBox bottomRow = new HBox(20, viewAppointmentsBtn, viewBillingBtn);
        bottomRow.setAlignment(Pos.CENTER);

        // Add all elements to the main VBox
        root.getChildren().addAll(welcome, subtitle, topRow, bottomRow, logoutBtn);

        // ========================= SCENE =========================
        Scene scene = new Scene(root, 600, 450);
        primaryStage.setScene(scene);
    }
}
