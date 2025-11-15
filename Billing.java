public class Billing {

    // Each billing record is linked to a specific appointment
    private final Appointment appointment;

    // The amount the patient needs to pay for the appointment
    private final double amount;

    // Shows whether the bill has been paid or not
    private boolean paid;

    // Constructor: creates a billing record for an appointment with an unpaid status
    public Billing(Appointment appointment, double amount) {
        this.appointment = appointment;
        this.amount = amount;
        this.paid = false;  // default: unpaid
    }

    // Marks the bill as paid
    public void markPaid() {
        this.paid = true;
    }

    // Returns whether the bill has been paid or not
    public boolean isPaid() {
        return paid;
    }

    // Returns the amount of this bill
    public double getAmount() {
        return amount;
    }

    // Returns the appointment associated with this billing
    public Appointment getAppointment() {
        return appointment;
    }

    // Prints the billing status to the console
    public void printStatus() {
        System.out.println("Billing Status: " + (paid ? "Paid" : "Not Paid"));
    }
}
