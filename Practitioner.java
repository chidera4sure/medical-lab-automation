/**
 * Represents a medical practitioner in the system.
 * Contains personal details, specialty, and unique ID.
 */
public class Practitioner {

    // Specialty of the practitioner (mutable)
    private String specialty;

    // Full name of the practitioner (immutable)
    private final String fullName;

    // Email address of the practitioner (immutable)
    private final String email;

    // Password for login (immutable, note: storing plain text for demo purposes)
    private final String password;

    // Unique practitioner ID (immutable)
    private final String practitionerID;

    /**
     * Constructor to create a Practitioner object
     *
     * @param specialty       The practitioner's specialty
     * @param fullName        Full name of the practitioner
     * @param email           Email address
     * @param password        Login password
     * @param practitionerID  Unique ID
     */
    public Practitioner(String specialty, String fullName, String email, String password, String practitionerID) {
        this.specialty = specialty;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.practitionerID = practitionerID;
    }

    /**
     * Get the practitioner's specialty
     * @return specialty as String
     */
    public String getSpecialty() {
        return specialty;
    }

    /**
     * Update the practitioner's specialty
     * @param newSpecialty new specialty to set
     */
    public void updateSpecialty(String newSpecialty) {
        this.specialty = newSpecialty;
    }

    /**
     * Get the practitioner's full name
     * @return fullName
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Get the practitioner's unique ID
     * @return practitionerID
     */
    public String getPractitionerID() {
        return practitionerID;
    }

    /**
     * Get the practitioner's email address
     * @return email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Optional: Returns a formatted string for easy display in UI
     * Example: "Dr. John Doe (Cardiology)"
     */
    @Override
    public String toString() {
        return fullName + " (" + specialty + ")";
    }
}
