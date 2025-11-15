public class Patient {
    // ========================= FIELDS =========================
    private final String fullName;     // Patient's full name (immutable)
    private String password;           // Patient's password
    private String email;              // Patient's email
    private String patientID;          // Unique patient identifier
    private String medicalHistory;     // Patient's medical history notes as a single string

    // ========================= CONSTRUCTOR =========================
    public Patient(String fullName, String password, String email, String patientID) {
        this.fullName = fullName;      // Initialize full name
        this.password = password;      // Initialize password
        this.email = email;            // Initialize email
        this.patientID = patientID;    // Initialize patient ID
        this.medicalHistory = "";      // Initialize medical history as empty string
    }

    // ========================= GETTERS =========================
    public String getFullName() {
        return fullName;               // Return patient's full name
    }

    public String getPatientID() {
        return patientID;              // Return patient's ID
    }

    public String getEmail() {
        return email;                  // Return patient's email
    }

    public String getMedicalHistory() {
        return medicalHistory;         // Return patient's medical history notes
    }

    // ========================= ADD MEDICAL NOTE =========================
    public void addMedicalNote(String note) {
        // Append a semicolon if medical history already has entries
        if (!medicalHistory.isEmpty()) medicalHistory += "; ";
        medicalHistory += note;        // Add the new note
    }
}
