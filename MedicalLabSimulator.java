
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class MedicalLabSimulator {

    // Scanner used for reading user input from the console
    private static final Scanner scanner = new Scanner(System.in);

    // Formatter for converting date/time strings into LocalDateTime and vice-versa
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ========================= ENTRY POINT OF THE SIMULATOR =========================
    public void start() {

        // Display system header
        System.out.println("========================");
        System.out.println(" MEDICAL LAB SYSTEM");
        System.out.println("========================");

        // Ask whether the user is a patient or practitioner
        System.out.print("Are you a (P)atient or (D)octor/Practitioner? ");
        String role = scanner.nextLine().trim().toLowerCase();

        // Direct the user to the correct menu based on input
        switch (role) {
            case "p":
                patientMenu();
                break;
            case "d":
                practitionerMenu();
                break;
            default:
                System.out.println("Invalid input. Please restart and enter P or D.");
                break;
        }
    }

    // ========================= PATIENT MAIN MENU =========================
    private void patientMenu() {
        while (true) {
            System.out.println("\n==== PATIENT MENU ====");
            System.out.println("1. Register as new patient");
            System.out.println("2. Login as patient");
            System.out.println("0. Exit");

            System.out.print("Enter choice: ");
            String choice = scanner.nextLine();

            // Handle menu selection
            switch (choice) {
                case "1":
                    registerPatient();
                    break;
                case "2":
                    patientLogin();
                    break;
                case "0":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option.");
                    break;
            }
        }
    }

    // ========================= PRACTITIONER MAIN MENU =========================
    private void practitionerMenu() {
        while (true) {
            System.out.println("\n==== PRACTITIONER MENU ====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("0. Exit");

            System.out.print("Enter choice: ");
            String choice = scanner.nextLine();

            // Handle menu selection
            switch (choice) {
                case "1":
                    registerPractitioner();
                    break;
                case "2":
                    practitionerLogin();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
                    break;
            }
        }
    }

    // ========================= WHAT PATIENT CAN DO AFTER LOGIN =========================
    private void patientActions(String patientId) {

        // Loop until user logs out
        while (true) {
            System.out.println("\n==== PATIENT ACTIONS ====");
            System.out.println("1. View Practitioners");
            System.out.println("2. Schedule Appointment");
            System.out.println("3. View My Appointments");
            System.out.println("4. View My Billing");
            System.out.println("0. Logout");

            System.out.print("Enter choice: ");
            String choice = scanner.nextLine();

            // Perform selected action
            switch (choice) {
                case "1":
                    viewPractitioners();
                    break;
                case "2":
                    scheduleAppointment(patientId);
                    break;
                case "3":
                    viewPatientAppointments(patientId);
                    break;
                case "4":
                    viewPatientBilling(patientId);
                    break;
                case "0":
                    return; // Exit to previous menu
                default:
                    System.out.println("Invalid choice.");
                    break;
            }
        }
    }

    // ========================= WHAT PRACTITIONER CAN DO AFTER LOGIN =========================
    private void practitionerActions(String practitionerId) {

        while (true) {
            System.out.println("\n==== PRACTITIONER ACTIONS ====");
            System.out.println("1. View Patients");
            System.out.println("2. View Appointments");
            System.out.println("3. Create Billing");
            System.out.println("4. Manage Appointments");
            System.out.println("0. Logout");

            System.out.print("Enter choice: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewPatients();
                    break;
                case "2":
                    viewAppointments();
                    break;
                case "3":
                    createBilling(practitionerId);
                    break;
                case "4":
                    manageAppointments(practitionerId);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
                    break;
            }
        }
    }

    // ========================= REGISTER A NEW PATIENT =========================
    private void registerPatient() {
        try (Connection conn = connect()) {

            // Collect patient information from the console
            System.out.print("Enter Patient ID: ");
            String patientId = scanner.nextLine();

            System.out.print("Enter Full Name: ");
            String fullName = scanner.nextLine();

            System.out.print("Enter Age: ");
            int age = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter Email: ");
            String email = scanner.nextLine();

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            // SQL insert query for patients table
            String sql = "INSERT INTO patients (patient_id, full_name, age, email, password) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, patientId);
            ps.setString(2, fullName);
            ps.setInt(3, age);
            ps.setString(4, email);
            ps.setString(5, password);

            ps.executeUpdate();
            System.out.println("Patient registered successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            // When ID or email already exists in the database
            System.out.println("Error: Patient ID or email already exists.");
        } catch (Exception e) {
        }
    }

    // ========================= PATIENT LOGIN PROCESS =========================
    private void patientLogin() {
        try (Connection conn = connect()) {

            System.out.print("Enter Patient ID: ");
            String pid = scanner.nextLine();

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            // SQL check for a matching patient
            String sql = "SELECT * FROM patients WHERE patient_id=? AND password=?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, pid);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            // If credentials match → login success
            if (rs.next()) {
                System.out.println("Welcome, " + rs.getString("full_name") + "!");
                patientActions(pid);
            } else {
                System.out.println("Invalid credentials.");
            }

        } catch (Exception e) {
        }
    }

    // ========================= REGISTER A NEW PRACTITIONER =========================
    private void registerPractitioner() {
        try (Connection conn = connect()) {

            System.out.print("Enter Practitioner ID: ");
            String practitionerId = scanner.nextLine();

            System.out.print("Enter Full Name: ");
            String fullName = scanner.nextLine();

            System.out.print("Enter Specialty: ");
            String specialty = scanner.nextLine();

            System.out.print("Enter Email: ");
            String email = scanner.nextLine();

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            // Insert into practitioner table
            String sql = "INSERT INTO practitioner (practitioner_id, full_name, specialty, email, password) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, practitionerId);
            ps.setString(2, fullName);
            ps.setString(3, specialty);
            ps.setString(4, email);
            ps.setString(5, password);

            ps.executeUpdate();
            System.out.println("Practitioner registered successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Error: Practitioner ID or email already exists.");
        } catch (Exception e) {
        }
    }

    // ========================= PRACTITIONER LOGIN PROCESS =========================
    private void practitionerLogin() {
        try (Connection conn = connect()) {

            System.out.print("Enter Practitioner ID: ");
            String did = scanner.nextLine();

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            // Check credentials
            String sql = "SELECT * FROM practitioner WHERE practitioner_id=? AND password=?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, did);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Welcome Dr. " + rs.getString("full_name") + "!");
                practitionerActions(did);
            } else {
                System.out.println("Invalid login details.");
            }

        } catch (Exception e) {
        }
    }

    // ========================= DISPLAY ALL PRACTITIONERS =========================
    private void viewPractitioners() {
        try (Connection conn = connect()) {

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM practitioner");

            System.out.println("\n=== Practitioners List ===");

            while (rs.next()) {
                System.out.println(
                        rs.getString("practitioner_id") + " | "
                        + rs.getString("full_name") + " | "
                        + rs.getString("specialty")
                );
            }

        } catch (Exception e) {
        }
    }

    // ========================= SCHEDULE AN APPOINTMENT =========================
    private void scheduleAppointment(String patientId) {
        try (Connection conn = connect()) {

            System.out.print("Enter Practitioner ID: ");
            String practitionerId = scanner.nextLine();

            System.out.print("Enter Appointment Date & Time (yyyy-MM-dd HH:mm): ");
            LocalDateTime dateTime = LocalDateTime.parse(scanner.nextLine(), fmt);

            // Insert new appointment into database
            String sql = "INSERT INTO appointment (patient_id, practitioner_id, date_time) VALUES (?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, patientId);
            ps.setString(2, practitionerId);
            ps.setTimestamp(3, Timestamp.valueOf(dateTime));

            ps.executeUpdate();
            System.out.println("Appointment scheduled successfully!");

        } catch (Exception e) {
        }
    }

    // ========================= VIEW PATIENT'S OWN APPOINTMENTS =========================
    private void viewPatientAppointments(String patientId) {
        try (Connection conn = connect()) {

            String sql = "SELECT * FROM appointment WHERE patient_id=?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, patientId);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n=== Your Appointments ===");

            while (rs.next()) {
                System.out.println(
                        "With Practitioner: " + rs.getString("practitioner_id")
                        + " | Date: " + rs.getTimestamp("date_time")
                );
            }

        } catch (Exception e) {
        }
    }

    // ========================= VIEW PATIENT'S BILLING RECORDS =========================
    private void viewPatientBilling(String patientId) {
        try (Connection conn = connect()) {

            String sql = "SELECT * FROM billing WHERE patient_id=?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, patientId);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n=== Billing Records ===");

            while (rs.next()) {
                System.out.println(
                        "₦" + rs.getDouble("amount") + " | " + rs.getString("description")
                );
            }

        } catch (Exception e) {
        }
    }

    // ========================= VIEW ALL PATIENTS =========================
    private void viewPatients() {
        try (Connection conn = connect()) {

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM patients");

            System.out.println("\n=== Registered Patients ===");

            while (rs.next()) {
                System.out.println(
                        rs.getString("patient_id") + " | " + rs.getString("full_name")
                );
            }

        } catch (Exception e) {
        }
    }

    // ========================= VIEW ALL APPOINTMENTS IN SYSTEM =========================
    private void viewAppointments() {
        try (Connection conn = connect()) {

            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM appointment");

            System.out.println("\n=== All Appointments ===");

            while (rs.next()) {
                System.out.println(
                        "Patient: " + rs.getString("patient_id")
                        + " | Practitioner: " + rs.getString("practitioner_id")
                        + " | Date: " + rs.getTimestamp("date_time")
                );
            }

        } catch (Exception e) {
        }
    }

    // ========================= PRACTITIONER MANAGES APPOINTMENTS =========================
    private void manageAppointments(String practitionerId) {
        try (Connection conn = connect()) {

            // Retrieve appointments belonging to this practitioner
            String sql = "SELECT * FROM appointment WHERE practitioner_id=?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, practitionerId);

            ResultSet rs = ps.executeQuery();

            System.out.println("\n=== Manage Your Appointments ===");

            while (rs.next()) {
                System.out.println(
                        "Appointment ID: " + rs.getInt("appointment_id")
                        + " | Patient: " + rs.getString("patient_id")
                        + " | Date: " + rs.getTimestamp("date_time")
                        + " | Status: " + rs.getString("status")
                );
            }

            // Ask which appointment to manage
            System.out.print("\nEnter Appointment ID to manage (or 0 to exit): ");
            int id = Integer.parseInt(scanner.nextLine());

            if (id == 0) {
                return;
            }

            // Action menu
            System.out.println("1. Accept");
            System.out.println("2. Decline");
            System.out.println("3. Reschedule");

            System.out.print("Choose action: ");
            int action = Integer.parseInt(scanner.nextLine());

            String updateSql = "";
            PreparedStatement updatePs;
            String newStatus = "";
            String patientEmail = "";
            String subject = "";
            String message = "";

            // Get patient email for notification
            String emailQuery
                    = "SELECT p.email FROM patients p "
                    + "JOIN appointment a ON p.patient_id=a.patient_id "
                    + "WHERE a.appointment_id=?";

            PreparedStatement emailPs = conn.prepareStatement(emailQuery);
            emailPs.setInt(1, id);

            ResultSet emailRs = emailPs.executeQuery();

            if (emailRs.next()) {
                patientEmail = emailRs.getString("email");
            }

            // Handle actions
            switch (action) {

                case 1: // Accept appointment
                    newStatus = "Accepted";
                    updateSql = "UPDATE appointment SET status=? WHERE appointment_id=?";
                    updatePs = conn.prepareStatement(updateSql);
                    updatePs.setString(1, newStatus);
                    updatePs.setInt(2, id);
                    updatePs.executeUpdate();

                    subject = "Appointment Accepted";
                    message = "Your appointment has been accepted by your practitioner.";

                    EmailSender.sendEmail(patientEmail, subject, message);

                    System.out.println("Appointment accepted and email sent.");
                    break;

                case 2: // Decline appointment
                    newStatus = "Declined";
                    updateSql = "UPDATE appointment SET status=? WHERE appointment_id=?";
                    updatePs = conn.prepareStatement(updateSql);
                    updatePs.setString(1, newStatus);
                    updatePs.setInt(2, id);
                    updatePs.executeUpdate();

                    subject = "Appointment Declined";
                    message = "Your appointment was declined. Please reschedule.";

                    EmailSender.sendEmail(patientEmail, subject, message);

                    System.out.println("Appointment declined. Email sent to patient.");
                    break;

                case 3: // Reschedule appointment
                    System.out.print("Enter new date and time (yyyy-MM-dd HH:mm): ");
                    LocalDateTime newDateTime = LocalDateTime.parse(scanner.nextLine(), fmt);

                    newStatus = "Rescheduled";
                    updateSql = "UPDATE appointment SET date_time=?, status=? WHERE appointment_id=?";

                    updatePs = conn.prepareStatement(updateSql);
                    updatePs.setTimestamp(1, Timestamp.valueOf(newDateTime));
                    updatePs.setString(2, newStatus);
                    updatePs.setInt(3, id);

                    updatePs.executeUpdate();

                    subject = "Appointment Rescheduled";
                    message = "Your appointment has been rescheduled to: " + newDateTime;

                    EmailSender.sendEmail(patientEmail, subject, message);

                    System.out.println("Appointment rescheduled and email sent.");
                    break;

                default:
                    System.out.println("Invalid action.");
                    break;
            }

        } catch (Exception e) {
        }
    }

    // ========================= CREATE BILLING RECORD =========================
    private void createBilling(String practitionerId) {
        try (Connection conn = connect()) {

            System.out.print("Enter Patient ID: ");
            String patientId = scanner.nextLine();

            System.out.print("Enter Amount: ");
            double amount = Double.parseDouble(scanner.nextLine());

            System.out.print("Enter Description: ");
            String desc = scanner.nextLine();

            // Insert billing details into database
            String sql = "INSERT INTO billing (patient_id, amount, description) VALUES (?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, patientId);
            ps.setDouble(2, amount);
            ps.setString(3, desc);

            ps.executeUpdate();
            System.out.println("Billing record created successfully!");

        } catch (Exception e) {
        }
    }

    // ========================= DATABASE CONNECTION HELPER =========================
    private Connection connect() throws Exception {

        // Load MySQL JDBC driver
        Class.forName("com.mysql.cj.jdbc.Driver");

        // Create sqlconnector object containing DB credentials
        sqlconnector sqlconnector = new sqlconnector();

        // Connect using credentials stored inside sqlconnector
        return DriverManager.getConnection(
                sqlconnector.URL,
                sqlconnector.USER,
                sqlconnector.PASSWORD
        );
    }
}
