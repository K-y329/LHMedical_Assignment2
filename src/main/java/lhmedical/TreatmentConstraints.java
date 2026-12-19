package lhmedical;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Executable checks corresponding to the OCL invariants and operation contracts in the report. */
public final class TreatmentConstraints {
    private TreatmentConstraints() { }

    public static void checkTreatmentCourseInvariant(TreatmentCourse TreatmentCourseRecord) {
        require(TreatmentCourseRecord != null, "TreatmentCourse cannot be null.");
        require(TreatmentCourseRecord.getPatient() != null, "A treatment course must be linked to exactly one patient.");
        require(!TreatmentCourseRecord.getAssignedPractitioners().isEmpty(), "A treatment course must have at least one assigned practitioner.");
        require(TreatmentCourseRecord.getContactPractitioner() != null, "A treatment course must have one contact practitioner.");
        require(TreatmentCourseRecord.getAssignedPractitioners().contains(TreatmentCourseRecord.getContactPractitioner()), "The contact practitioner must be one of the assigned practitioners.");
        require(TreatmentCourseRecord.getTreatmentPlan() != null, "A treatment course must have one treatment plan.");
        require(TreatmentCourseRecord.getTreatmentCost() != null, "A treatment course must have one treatment-cost record.");
        if (TreatmentCourseRecord.getCourseStatus() == CourseStatus.COMPLETED) {
            require(TreatmentCourseRecord.getActualEndDate() != null, "A completed course must have an actual completion date.");
            require(TreatmentCourseRecord.getTreatmentCost().isFinalCostRecorded(), "A completed course must have a recorded final cost.");
        }
    }

    public static void checkTreatmentPlanInvariant(TreatmentPlan CoursePlan) {
        require(CoursePlan != null, "Treatment plan cannot be null.");
        require(CoursePlan.getEstimatedDuration() > 0, "Treatment duration must be greater than zero.");
        require(CoursePlan.getTreatmentDescription() != null && !CoursePlan.getTreatmentDescription().isBlank(), "Treatment description is required.");
    }

    public static void checkTreatmentCostInvariant(TreatmentCost CourseCost) {
        require(CourseCost != null, "Treatment cost cannot be null.");
        require(nonNegative(CourseCost.getEstimatedCost()), "Estimated cost cannot be negative.");
        require(nonNegative(CourseCost.getFinalCost()), "Final cost cannot be negative.");
        require(nonNegative(CourseCost.getRestartFee()), "Restart fee cannot be negative.");
        require(nonNegative(CourseCost.getInsuranceCoverageAmount()), "Insurance coverage cannot be negative.");
        require(nonNegative(CourseCost.getPatientPayableAmount()), "Patient-payable amount cannot be negative.");
        require(nonNegative(CourseCost.getAdditionalSurcharge()), "Additional surcharge cannot be negative.");
        require(nonNegative(CourseCost.getAmountPaid()), "Amount paid cannot be negative.");
        require(CourseCost.getAmountPaid().compareTo(CourseCost.getPatientPayableAmount()) <= 0,
                "Amount paid cannot exceed the patient-payable amount.");
        require(CourseCost.getInsuranceCoverageAmount().compareTo(CourseCost.getEstimatedCost()) <= 0,
                "Insurance coverage cannot exceed the estimated treatment cost.");
        if (CourseCost.getInsuranceApprovalStatus() == InsuranceApprovalStatus.APPROVED) {
            require(CourseCost.getInsurancePolicy() != null, "Approved insurance must reference a policy.");
            require(CourseCost.getInsuranceCoverageAmount().compareTo(CourseCost.getInsurancePolicy().getCoverageLimit()) <= 0,
                    "Insurance coverage cannot exceed the policy coverage limit.");
        }
    }

    public static void checkNotificationInvariant(Notification NotificationRecord) {
        require(NotificationRecord != null, "Notification cannot be null.");
        boolean HasPatient = NotificationRecord.getPatientRecipient() != null;
        boolean HasPractitioner = NotificationRecord.getPractitionerRecipient() != null;
        require(HasPatient ^ HasPractitioner, "A notification must be addressed to either one patient or one practitioner, but not both.");
    }

    public static void checkPrescriptionInvariant(Prescription PrescriptionRecord) {
        require(PrescriptionRecord != null, "Prescription cannot be null.");
        require(PrescriptionRecord.getTreatmentCourse() != null, "Prescription must belong to one treatment course.");
        require(PrescriptionRecord.getIssuingPractitioner() != null, "Prescription must have one issuing practitioner.");
        require(PrescriptionRecord.getTreatmentCourse().getAssignedPractitioners().contains(PrescriptionRecord.getIssuingPractitioner()),
                "The issuing practitioner must be assigned to the treatment course.");
        require(PrescriptionRecord.getIssueDate() != null && !PrescriptionRecord.getIssueDate().isAfter(LocalDate.now()),
                "Prescription issue date cannot be in the future.");
    }

    public static void checkInsurancePolicyInvariant(InsurancePolicy InsurancePolicyRecord) {
        require(InsurancePolicyRecord != null, "Insurance policy cannot be null.");
        require(nonNegative(InsurancePolicyRecord.getCoverageLimit()), "Policy coverage limit cannot be negative.");
        require(nonNegative(InsurancePolicyRecord.getAdditionalSurcharge()), "Policy surcharge cannot be negative.");
        require(InsurancePolicyRecord.getPatient() != null && InsurancePolicyRecord.getProvider() != null, "Policy must belong to one patient and one provider.");
    }

    public static boolean nonNegative(BigDecimal Value) { return Value != null && Value.signum() >= 0; }

    private static void require(boolean Condition, String Message) {
        if (!Condition) throw new IllegalStateException(Message);
    }
}
