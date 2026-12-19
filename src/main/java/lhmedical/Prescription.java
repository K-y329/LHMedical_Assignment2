package lhmedical;

import java.time.LocalDate;

public class Prescription {
    private final int PrescriptionId;
    private final String MedicationDetails;
    private final boolean Repeatable;
    private PrescriptionStatus PrescriptionState;
    private final LocalDate IssueDate;
    private final TreatmentCourse LinkedTreatmentCourse;
    private final Practitioner IssuingPractitioner;

    public Prescription(int PrescriptionId, String MedicationDetails, boolean Repeatable,
                        TreatmentCourse TreatmentCourseRecord, Practitioner IssuingPractitioner) {
        if (PrescriptionId <= 0) throw new IllegalArgumentException("Prescription ID must be positive.");
        if (MedicationDetails == null || MedicationDetails.isBlank()) throw new IllegalArgumentException("Medication details are required.");
        if (TreatmentCourseRecord == null || IssuingPractitioner == null) throw new IllegalArgumentException("Prescription requires a course and practitioner.");
        if (!TreatmentCourseRecord.getAssignedPractitioners().contains(IssuingPractitioner)) {
            throw new IllegalArgumentException("Issuing practitioner must be assigned to the treatment course.");
        }
        this.PrescriptionId = PrescriptionId;
        this.MedicationDetails = MedicationDetails.trim();
        this.Repeatable = Repeatable;
        this.LinkedTreatmentCourse = TreatmentCourseRecord;
        this.IssuingPractitioner = IssuingPractitioner;
        this.IssueDate = LocalDate.now();
        this.PrescriptionState = PrescriptionStatus.ACTIVE;
    }
    public int getPrescriptionID() { return PrescriptionId; }
    public String getMedicationDetails() { return MedicationDetails; }
    public boolean isRepeatable() { return Repeatable; }
    public PrescriptionStatus getPrescriptionStatus() { return PrescriptionState; }
    public LocalDate getIssueDate() { return IssueDate; }
    public TreatmentCourse getTreatmentCourse() { return LinkedTreatmentCourse; }
    public Practitioner getIssuingPractitioner() { return IssuingPractitioner; }
    public void generateRepeatPrescription() {
        if (!Repeatable) throw new IllegalStateException("This prescription is not repeatable.");
        if (PrescriptionState != PrescriptionStatus.ACTIVE) throw new IllegalStateException("Only an active prescription can be repeated.");
    }
    public void suspendPrescription() {
        if (PrescriptionState == PrescriptionStatus.CANCELLED) throw new IllegalStateException("A cancelled prescription cannot be suspended.");
        PrescriptionState = PrescriptionStatus.SUSPENDED;
    }
    public void cancelPrescription() { PrescriptionState = PrescriptionStatus.CANCELLED; }
}
