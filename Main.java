/**
 * Entry point of the Medical Lab Simulator application.
 * This class simply creates an instance of the simulator
 * and starts the program.
 */
public class Main {

    public static void main(String[] args) {

        // Create the main simulator object.
        // This object is expected to manage the app workflow.
        MedicalLabSimulator simulator = new MedicalLabSimulator();

        // Start the simulator.
        // This likely initializes screens, loads resources, etc.
        simulator.start();
    }
}
