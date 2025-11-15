import java.time.LocalDateTime;

public class Appointment {

    // The patient who booked the appointment
    private Patient patient;

    // The doctor/practitioner the appointment is scheduled with
    private Practitioner practitioner;

    // The exact date and time of the appointment
    private LocalDateTime dateTime;

    // The current status of the appointment (SCHEDULED, CANCELLED, RESCHEDULED)
    private String status;

    // Constructor: creates a new appointment with initial status "SCHEDULED"
    public Appointment(Patient patient, Practitioner practitioner, LocalDateTime dateTime) {
        this.patient = patient;
        this.practitioner = practitioner;
        this.dateTime = dateTime;
        this.status = "SCHEDULED"; // default status when appointment is created
    }

    // Method to cancel the appointment
    public void cancel() {
        this.status = "CANCELLED";
    }

    // Method to change the appointment time
    public void reschedule(LocalDateTime newDateTime) {
        this.dateTime = newDateTime;
        this.status = "RESCHEDULED";
    }

    // Returns current appointment status
    public String getStatus() {
        return status;
    }

    // Returns the patient object associated with this appointment
    public Patient getPatient() {
        return patient;
    }

    // Returns the practitioner object associated with this appointment
    public Practitioner getPractitioner() {
        return practitioner;
    }

    // Returns the scheduled date and time of the appointment
    public LocalDateTime getDateTime() {
        return dateTime;
    }
}
