package lhmedical;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TreatmentCourse {
    private final int CourseId;
    private final Patient PatientRecord;
    private LocalDate StartDate;
    private LocalDate ExpectedEndDate;
    private LocalDate ActualEndDate;
    private CourseStatus CourseStatusValue;
    private final List<Practitioner> AssignedPractitioners = new ArrayList<>();
    private Practitioner ContactPractitioner;
    private TreatmentPlan TreatmentPlan;
    private TreatmentCost TreatmentCost;
    private final List<Notification> Notifications = new ArrayList<>();
    private final List<Prescription> Prescriptions = new ArrayList<>();
    private final List<TreatmentService> TreatmentServices = new ArrayList<>();

    public TreatmentCourse(int CourseId, Patient PatientRecord, LocalDate StartDate) {
        if (CourseId <= 0) throw new IllegalArgumentException("Course ID must be positive.");
        if (PatientRecord == null) throw new IllegalArgumentException("A treatment course must belong to one patient.");
        if (StartDate == null) throw new IllegalArgumentException("Start date is required.");
        this.CourseId = CourseId;
        this.PatientRecord = PatientRecord;
        this.StartDate = StartDate;
        this.CourseStatusValue = CourseStatus.PLANNING;
    }
    public int getCourseID() { return CourseId; }
    public Patient getPatient() { return PatientRecord; }
    public LocalDate getStartDate() { return StartDate; }
    public LocalDate getExpectedEndDate() { return ExpectedEndDate; }
    public LocalDate getActualEndDate() { return ActualEndDate; }
    public CourseStatus getCourseStatus() { return CourseStatusValue; }
    public List<Practitioner> getAssignedPractitioners() { return Collections.unmodifiableList(AssignedPractitioners); }
    public Practitioner getContactPractitioner() { return ContactPractitioner; }
    public TreatmentPlan getTreatmentPlan() { return TreatmentPlan; }
    public TreatmentCost getTreatmentCost() { return TreatmentCost; }
    public List<Notification> getNotifications() { return Collections.unmodifiableList(Notifications); }
    public List<Prescription> getPrescriptions() { return Collections.unmodifiableList(Prescriptions); }
    public List<TreatmentService> getTreatmentServices() { return Collections.unmodifiableList(TreatmentServices); }

    public void assignPractitioner(Practitioner AssignedPractitioner) {
        if (AssignedPractitioner == null) throw new IllegalArgumentException("Practitioner cannot be null.");
        if (!AssignedPractitioners.contains(AssignedPractitioner)) {
            AssignedPractitioners.add(AssignedPractitioner);
            AssignedPractitioner.addAssignedCourse(this);
        }
    }
    public void assignContactPractitioner(Practitioner AssignedPractitioner) {
        if (AssignedPractitioner == null || !AssignedPractitioners.contains(AssignedPractitioner)) {
            throw new IllegalArgumentException("Contact practitioner must be assigned to this course.");
        }
        ContactPractitioner = AssignedPractitioner;
    }
    public void setTreatmentPlan(TreatmentPlan CoursePlan) {
        if (CoursePlan == null) throw new IllegalArgumentException("A treatment course must have one treatment plan.");
        if (TreatmentPlan != null && TreatmentPlan != CoursePlan) throw new IllegalStateException("A treatment course can have only one treatment plan.");
        TreatmentPlan = CoursePlan;
        refreshExpectedEndDate();
    }
    public void setTreatmentCost(TreatmentCost CourseCost) {
        if (CourseCost == null) throw new IllegalArgumentException("A treatment course must have one treatment cost.");
        if (TreatmentCost != null && TreatmentCost != CourseCost) throw new IllegalStateException("A treatment course can have only one treatment-cost record.");
        TreatmentCost = CourseCost;
    }
    public void refreshExpectedEndDate() {
        if (TreatmentPlan != null) ExpectedEndDate = StartDate.plusDays(TreatmentPlan.getEstimatedDuration());
    }
    public void updatePlan(String Description, int Duration) {
    if (CourseStatusValue == CourseStatus.COMPLETED || CourseStatusValue == CourseStatus.CANCELLED) {
        throw new IllegalStateException("A completed or cancelled course cannot be edited.");
    }

    if (TreatmentCost != null && TreatmentCost.getAmountPaid().signum() > 0) {
        throw new IllegalStateException(
            "A treatment plan cannot be edited after a payment has been recorded."
        );
    }

    if (TreatmentPlan == null) {
        throw new IllegalStateException("Treatment plan has not been created.");
    }

    TreatmentPlan.updatePlan(Description, Duration);
    TreatmentPlan.resetApproval();
    refreshExpectedEndDate();
    CourseStatusValue = CourseStatus.PLANNING;

    if (TreatmentCost != null) {
        TreatmentCost.invalidateEstimate();
    }
}
    
    public void markReady() {
        if (AssignedPractitioners.isEmpty() || ContactPractitioner == null || TreatmentPlan == null || TreatmentCost == null) {
            throw new IllegalStateException("Course requires a practitioner, contact practitioner, treatment plan and cost.");
        }
        if (TreatmentCost.getCostApprovalStatus() != CostApprovalStatus.APPROVED || !TreatmentCost.isEstimateAvailable()) {
            throw new IllegalStateException("A current estimated cost must be approved before the course becomes ready.");
        }
        if (!"Approved".equals(TreatmentPlan.getPlanStatus())) {
            throw new IllegalStateException("Treatment plan must be approved before the course becomes ready.");
        }
        CourseStatusValue = CourseStatus.READY;
    }
    public void markInProgress() {
        if (CourseStatusValue != CourseStatus.READY) throw new IllegalStateException("Only an approved course can start treatment.");
        CourseStatusValue = CourseStatus.IN_PROGRESS;
    }
    public void markNotApproved() { CourseStatusValue = CourseStatus.NOT_APPROVED; }
    public void cancelCourse() {
        if (CourseStatusValue == CourseStatus.COMPLETED) throw new IllegalStateException("A completed course cannot be cancelled.");
        CourseStatusValue = CourseStatus.CANCELLED;
    }
    public void restartCourse() {
        if (CourseStatusValue != CourseStatus.CANCELLED && CourseStatusValue != CourseStatus.COMPLETED) {
            throw new IllegalStateException("Only a completed or cancelled course can be restarted.");
        }
        StartDate = LocalDate.now();
        ActualEndDate = null;
        CourseStatusValue = CourseStatus.PLANNING;
        if (TreatmentPlan != null) TreatmentPlan.resetApproval();
        refreshExpectedEndDate();
    }
    public void completeCourse() {
        if (CourseStatusValue != CourseStatus.READY && CourseStatusValue != CourseStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only a ready or in-progress course can be completed.");
        }
        if (TreatmentCost == null || !TreatmentCost.isFinalCostRecorded()) {
            throw new IllegalStateException("A valid final cost is required.");
        }
        ActualEndDate = LocalDate.now();
        CourseStatusValue = CourseStatus.COMPLETED;
    }
    public void addNotification(Notification NotificationRecord) {
        if (NotificationRecord == null) throw new IllegalArgumentException("Notification cannot be null.");
        if (!Notifications.contains(NotificationRecord)) Notifications.add(NotificationRecord);
    }
    public void addTreatmentService(TreatmentService TreatmentServiceRecord) {
        if (TreatmentServiceRecord == null) throw new IllegalArgumentException("Treatment service cannot be null.");
        TreatmentServices.add(TreatmentServiceRecord);
    }
    public void addPrescription(Prescription PrescriptionRecord) {
        if (PrescriptionRecord == null) throw new IllegalArgumentException("Prescription cannot be null.");
        if (!Prescriptions.contains(PrescriptionRecord)) Prescriptions.add(PrescriptionRecord);
    }
}
