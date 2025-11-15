import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX application class.
 * This class initializes JavaFX, creates the main window (stage),
 * and loads the first screen the user should see.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {

        // Set the window title shown on the top bar
        primaryStage.setTitle("Medical Lab Simulator");

        // Create an instance of the LandingScreen and display it.
        // This is the first page the user will see when the app starts.
        LandingScreen landingScreen = new LandingScreen(primaryStage);
        landingScreen.show();

        // Make the application window visible
        primaryStage.show();
    }

    /**
     * The true entry point of a JavaFX application.
     * launch(args) will internally call the start() method above.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
