import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class LandingScreen {

    private Stage primaryStage; 
    // This will store the main application window so we can switch scenes.

    public LandingScreen(Stage primaryStage) {
        // Constructor: receives the main stage and stores it.
        this.primaryStage = primaryStage;
    }

    /**
     * Show the landing screen
     */
    public void show() {

        // Root layout using VBox so buttons and title stack vertically.
        VBox root = new VBox(25); // spacing between components
        root.setAlignment(Pos.CENTER); // center everything
        root.setPadding(new Insets(50)); // space around the layout
        root.setStyle("-fx-background-color: #f0f8ff;"); // light blue background

        // Title label text
        Text title = new Text("Welcome to Medical Lab");
        title.setFont(Font.font("Arial", 28)); // font size and family
        title.setFill(Color.web("#003366")); // dark blue color

        // Creating three main buttons
        Button patientLoginBtn = new Button("Patient Login");
        Button patientSignupBtn = new Button("Patient Signup");
        Button practitionerLoginBtn = new Button("Practitioner Login");

        // CSS styling applied to all buttons
        String btnStyle = "-fx-background-color: #003366; -fx-text-fill: white; -fx-font-size: 16px; "
                + "-fx-font-weight: bold; -fx-padding: 10 30 10 30;";
        patientLoginBtn.setStyle(btnStyle);
        patientSignupBtn.setStyle(btnStyle);
        practitionerLoginBtn.setStyle(btnStyle);

        // When the user clicks “Patient Login”, navigate to the PatientLoginScreen
        patientLoginBtn.setOnAction(e -> {
            PatientLoginScreen patientLogin = new PatientLoginScreen(primaryStage);
            patientLogin.show(); // Switch to patient login screen
        });

        // When the user clicks “Patient Signup”, navigate to the PatientSignUpScreen
        patientSignupBtn.setOnAction(e -> {
            PatientSignUpScreen patientSignup = new PatientSignUpScreen(primaryStage);
            patientSignup.show(); // Switch to patient sign up screen
        });

        // When the user clicks “Practitioner Login”, navigate to PractitionerLoginScreen
        practitionerLoginBtn.setOnAction(e -> {
            PractitionerLoginScreen practitionerLogin = new PractitionerLoginScreen(primaryStage);
            practitionerLogin.show();
        });

        // Add all UI elements to the layout
        root.getChildren().addAll(title, patientLoginBtn, patientSignupBtn, practitionerLoginBtn);

        // Create the scene and attach it to the main window
        Scene scene = new Scene(root, 400, 400);
        primaryStage.setScene(scene);
    }
}
