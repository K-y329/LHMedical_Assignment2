package lhmedical;

import java.time.LocalDateTime;

public class Notification {
    private final int NotificationId;
    private final String Message;
    private final LocalDateTime DateTimeSent;
    private NotificationStatus NotificationState;
    private final Patient PatientRecipient;
    private final Practitioner PractitionerRecipient;

    public Notification(int NotificationId, String Message, Patient PatientRecipient, Practitioner PractitionerRecipient) {
        if (NotificationId <= 0) throw new IllegalArgumentException("Notification ID must be positive.");
        if (Message == null || Message.isBlank()) throw new IllegalArgumentException("Notification message is required.");
        if ((PatientRecipient == null) == (PractitionerRecipient == null)) {
            throw new IllegalArgumentException("A notification must have exactly one recipient: a patient OR a practitioner.");
        }
        this.NotificationId = NotificationId;
        this.Message = Message.trim();
        this.PatientRecipient = PatientRecipient;
        this.PractitionerRecipient = PractitionerRecipient;
        this.DateTimeSent = LocalDateTime.now();
        this.NotificationState = NotificationStatus.CREATED;
    }
    public int getNotificationID() { return NotificationId; }
    public String getMessage() { return Message; }
    public LocalDateTime getDateTimeSent() { return DateTimeSent; }
    public NotificationStatus getNotificationStatus() { return NotificationState; }
    public Patient getPatientRecipient() { return PatientRecipient; }
    public Practitioner getPractitionerRecipient() { return PractitionerRecipient; }
    public String getRecipientType() { return PatientRecipient != null ? "Patient" : "Practitioner"; }
    public void sendNotification() { NotificationState = NotificationStatus.SENT; }
}
