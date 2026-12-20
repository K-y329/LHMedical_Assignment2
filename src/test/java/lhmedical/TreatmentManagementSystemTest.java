package lhmedical;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** JUnit 4 tests for the Manage Patient Treatment Course use case. */
public class TreatmentManagementSystemTest {

    private TreatmentManagementSystem TreatmentSystem;
    private Patient PatientRecord;
    private Practitioner ContactPractitioner;
    private Practitioner SpecialistPractitioner;
    private InsuranceProvider InsuranceProviderRecord;
    private InsurancePolicy ValidInsurancePolicy;

    @Before
    public void setUp() {
        TreatmentSystem = new TreatmentManagementSystem("Test LH Medical System");
        PatientRecord = new Patient(1001, "Test Patient", LocalDate.of(1990, 1, 1), "07000 000001");
        PatientRecord.setMedicalHistory(new MedicalHistory(5001, "None", "None", "Seeded test history."));
        ContactPractitioner = new Practitioner(2001, "Dr Test", "General Practitioner", "020 0000 0001");
        SpecialistPractitioner = new Practitioner(2002, "Dr Specialist", "Cardiology", "020 0000 0002");
        InsuranceProviderRecord = new InsuranceProvider(3001, "Test Insurer", "020 0000 0003", "test@example.test");
        ValidInsurancePolicy = new InsurancePolicy(4001, "POL-TEST", bd("900"),
                LocalDate.now().plusMonths(6), "Active", bd("50"), PatientRecord, InsuranceProviderRecord);

        TreatmentSystem.registerPatient(PatientRecord);
        TreatmentSystem.registerPractitioner(ContactPractitioner);
        TreatmentSystem.registerPractitioner(SpecialistPractitioner);
        TreatmentSystem.registerInsuranceProvider(InsuranceProviderRecord);
        TreatmentSystem.registerInsurancePolicy(ValidInsurancePolicy);
    }

    @Test
    public void registerPatientRejectsDuplicateId() {
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.registerPatient(PatientRecord));
        assertEquals(1, TreatmentSystem.getPatients().size());
    }

    @Test
    public void patientRejectsNonPositiveId() {
        assertThrows(IllegalArgumentException.class, () -> new Patient(0, "Test Patient",
                LocalDate.of(1990, 1, 1), "07000 000001"));
        assertThrows(IllegalArgumentException.class, () -> new Patient(-1, "Test Patient",
                LocalDate.of(1990, 1, 1), "07000 000001"));
    }

    @Test
    public void patientRejectsBlankOrNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Patient(1101, " ",
                LocalDate.of(1990, 1, 1), "07000 000001"));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1102, null,
                LocalDate.of(1990, 1, 1), "07000 000001"));
    }

    @Test
    public void patientRejectsNullOrFutureDateOfBirth() {
        assertThrows(IllegalArgumentException.class, () -> new Patient(1103, "Test Patient",
                null, "07000 000001"));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1104, "Test Patient",
                LocalDate.now().plusDays(1), "07000 000001"));
    }

    @Test
    public void patientRejectsBlankOrNullContactNumber() {
        assertThrows(IllegalArgumentException.class, () -> new Patient(1105, "Test Patient",
                LocalDate.of(1990, 1, 1), " "));
        assertThrows(IllegalArgumentException.class, () -> new Patient(1106, "Test Patient",
                LocalDate.of(1990, 1, 1), null));
    }

    @Test
    public void invalidPatientUpdateDoesNotPartiallyChangeExistingDetails() {
        assertThrows(IllegalArgumentException.class, () -> PatientRecord.updateDetails(
                "Changed Name", LocalDate.now().plusDays(1), "07000 000099"));
        assertEquals("Test Patient", PatientRecord.getFullName());
        assertEquals(LocalDate.of(1990, 1, 1), PatientRecord.getDateOfBirth());
        assertEquals("07000 000001", PatientRecord.getContactNumber());
    }

    @Test
    public void patientDetailsCanBeUpdatedWithValidValues() {
        PatientRecord.updateDetails("Updated Patient", LocalDate.of(1992, 5, 6), "07111 222333");
        assertEquals("Updated Patient", PatientRecord.getFullName());
        assertEquals(LocalDate.of(1992, 5, 6), PatientRecord.getDateOfBirth());
        assertEquals("07111 222333", PatientRecord.getContactNumber());
    }

    @Test
    public void createCourseLinksPatientPlanAndPractitioner() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        assertEquals(CourseStatus.PLANNING, TreatmentCourseRecord.getCourseStatus());
        assertEquals(1, TreatmentCourseRecord.getAssignedPractitioners().size());
        assertSame(ContactPractitioner, TreatmentCourseRecord.getContactPractitioner());
        assertSame(TreatmentCourseRecord, PatientRecord.getTreatmentCourses().get(0));
        TreatmentConstraints.checkTreatmentCourseInvariant(TreatmentCourseRecord);
    }

    @Test
    public void courseWithoutAssignedPractitionerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.startTreatmentCourse(
                8100, PatientRecord.getPatientID(), List.of(), ContactPractitioner.getPractitionerID(),
                new TreatmentPlan(6100, "Assessment", 4), new TreatmentCost(7100)));
    }

    @Test
    public void contactPractitionerMustBeAssignedToCourse() {
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.startTreatmentCourse(
                8101, PatientRecord.getPatientID(), List.of(ContactPractitioner.getPractitionerID()), SpecialistPractitioner.getPractitionerID(),
                new TreatmentPlan(6101, "Assessment", 4), new TreatmentCost(7101)));
        assertEquals(0, PatientRecord.getTreatmentCourses().size());
    }

    @Test
    public void treatmentDurationMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new TreatmentPlan(6102, "Invalid duration", 0));
        assertThrows(IllegalArgumentException.class, () -> new TreatmentPlan(6103, "Negative duration", -2));
    }

    @Test
    public void treatmentEstimateAddsBaseAndAdditionalCosts() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        BigDecimal Estimate = TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("500"), bd("75.50"));
        assertMoney("575.50", Estimate);
        assertMoney("575.50", TreatmentCourseRecord.getTreatmentCost().getPatientPayableAmount());
    }

    @Test
    public void negativeTreatmentCostIsRejected() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.estimateTreatmentCost(
                TreatmentCourseRecord.getCourseID(), bd("-1"), bd("0")));
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.estimateTreatmentCost(
                TreatmentCourseRecord.getCourseID(), bd("100"), bd("-1")));
    }


    @Test
    public void treatmentEstimateRejectsNullInputs() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.estimateTreatmentCost(
                TreatmentCourseRecord.getCourseID(), null, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.estimateTreatmentCost(
                TreatmentCourseRecord.getCourseID(), bd("100"), null));
    }

    @Test
    public void serviceAndDeliveryFeesAreIncludedInEstimate() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.provideTreatmentService(TreatmentCourseRecord.getCourseID(),
                new ConsultationService("Cardiology", bd("80"), new InHouseService("Clinic", bd("10"))));
        BigDecimal Estimate = TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("200"), bd("20"));
        assertMoney("310.00", Estimate);
    }

    @Test
    public void approvedInsuranceAppliesCoverageLimitAndSurcharge() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("850"), bd("75"));
        assertTrue(TreatmentSystem.requestInsuranceApproval(TreatmentCourseRecord.getCourseID(), ValidInsurancePolicy.getPolicyID()));
        TreatmentSystem.processInsuranceDecision(TreatmentCourseRecord.getCourseID(), InsuranceApprovalStatus.APPROVED);
        TreatmentCost CourseCost = TreatmentCourseRecord.getTreatmentCost();
        assertMoney("925.00", CourseCost.getEstimatedCost());
        assertMoney("900.00", CourseCost.getInsuranceCoverageAmount());
        assertMoney("75.00", CourseCost.getPatientPayableAmount());
        TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID());
        assertEquals(CourseStatus.READY, TreatmentCourseRecord.getCourseStatus());
    }

    @Test
    public void insuranceCannotBeRequestedBeforeCurrentEstimate() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.requestInsuranceApproval(
                TreatmentCourseRecord.getCourseID(), ValidInsurancePolicy.getPolicyID()));
    }

    @Test
    public void insurancePolicyMustBelongToCoursePatient() {
        Patient OtherPatient = new Patient(1002, "Other Patient", LocalDate.of(1988, 2, 2), "07000 000002");
        TreatmentSystem.registerPatient(OtherPatient);
        InsurancePolicy OtherPolicy = new InsurancePolicy(4002, "POL-OTHER", bd("1000"),
                LocalDate.now().plusMonths(6), "Active", bd("0"), OtherPatient, InsuranceProviderRecord);
        TreatmentSystem.registerInsurancePolicy(OtherPolicy);
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("200"), bd("0"));
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.requestInsuranceApproval(
                TreatmentCourseRecord.getCourseID(), OtherPolicy.getPolicyID()));
    }

    @Test
    public void expiredInsurancePolicyIsRecordedAsDenied() {
        InsurancePolicy ExpiredPolicy = new InsurancePolicy(4003, "POL-OLD", bd("1000"),
                LocalDate.now().minusDays(1), "Active", bd("0"), PatientRecord, InsuranceProviderRecord);
        TreatmentSystem.registerInsurancePolicy(ExpiredPolicy);
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("200"), bd("0"));
        assertFalse(TreatmentSystem.requestInsuranceApproval(TreatmentCourseRecord.getCourseID(), ExpiredPolicy.getPolicyID()));
        assertEquals(InsuranceApprovalStatus.DENIED, TreatmentCourseRecord.getTreatmentCost().getInsuranceApprovalStatus());
    }

    @Test
    public void insuranceDecisionCanOnlyBeProcessedOnce() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("400"), bd("0"));
        TreatmentSystem.requestInsuranceApproval(TreatmentCourseRecord.getCourseID(), ValidInsurancePolicy.getPolicyID());
        TreatmentSystem.processInsuranceDecision(TreatmentCourseRecord.getCourseID(), InsuranceApprovalStatus.DENIED);
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.processInsuranceDecision(
                TreatmentCourseRecord.getCourseID(), InsuranceApprovalStatus.APPROVED));
    }

    @Test
    public void deniedInsuranceRequiresExplicitSelfPaymentDecision() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("400"), bd("25"));
        TreatmentSystem.requestInsuranceApproval(TreatmentCourseRecord.getCourseID(), ValidInsurancePolicy.getPolicyID());
        TreatmentSystem.processInsuranceDecision(TreatmentCourseRecord.getCourseID(), InsuranceApprovalStatus.DENIED);
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID()));
        TreatmentSystem.handleInsuranceDenial(TreatmentCourseRecord.getCourseID(), true);
        TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID());
        assertEquals(CourseStatus.READY, TreatmentCourseRecord.getCourseStatus());
        assertMoney("425.00", TreatmentCourseRecord.getTreatmentCost().getPatientPayableAmount());
    }

    @Test
    public void declinedSelfPaymentStopsTreatment() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("400"), bd("0"));
        TreatmentSystem.requestInsuranceApproval(TreatmentCourseRecord.getCourseID(), ValidInsurancePolicy.getPolicyID());
        TreatmentSystem.processInsuranceDecision(TreatmentCourseRecord.getCourseID(), InsuranceApprovalStatus.DENIED);
        TreatmentSystem.handleInsuranceDenial(TreatmentCourseRecord.getCourseID(), false);
        assertEquals(CourseStatus.NOT_APPROVED, TreatmentCourseRecord.getCourseStatus());
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID()));
    }

    @Test
    public void patientCanRejectEstimatedTreatmentCost() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("300"), bd("0"));
        TreatmentSystem.rejectTreatmentCost(TreatmentCourseRecord.getCourseID());
        assertEquals(CostApprovalStatus.REJECTED, TreatmentCourseRecord.getTreatmentCost().getCostApprovalStatus());
        assertEquals(CourseStatus.NOT_APPROVED, TreatmentCourseRecord.getCourseStatus());
    }

    @Test
    public void rejectedCostRequiresNewEstimateBeforeApproval() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("300"), bd("0"));
        TreatmentSystem.rejectTreatmentCost(TreatmentCourseRecord.getCourseID());
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID()));
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("325"), bd("0"));
        TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID());
        assertEquals(CourseStatus.READY, TreatmentCourseRecord.getCourseStatus());
    }

    @Test
    public void editTreatmentDurationInvalidatesOldEstimate() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("300"), bd("0"));
        TreatmentSystem.editTreatmentCourse(TreatmentCourseRecord.getCourseID(), "Revised assessment", 14);
        assertEquals(14, TreatmentCourseRecord.getTreatmentPlan().getEstimatedDuration());
        assertEquals(LocalDate.now().plusDays(14), TreatmentCourseRecord.getExpectedEndDate());
        assertFalse(TreatmentCourseRecord.getTreatmentCost().isEstimateAvailable());
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID()));
    }

    @Test
    public void paymentRequiresApprovalAndCannotExceedBalance() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("100"), bd("0"));
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.recordPayment(TreatmentCourseRecord.getCourseID(), bd("10")));
        TreatmentSystem.confirmSelfPayment(TreatmentCourseRecord.getCourseID());
        TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID());
        TreatmentSystem.recordPayment(TreatmentCourseRecord.getCourseID(), bd("40"));
        assertEquals("Partially Paid", TreatmentCourseRecord.getTreatmentCost().getPaymentStatus());
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.recordPayment(TreatmentCourseRecord.getCourseID(), bd("61")));
        TreatmentSystem.recordPayment(TreatmentCourseRecord.getCourseID(), bd("60"));
        assertEquals("Paid", TreatmentCourseRecord.getTreatmentCost().getPaymentStatus());
    }

    @Test
    public void treatmentPlanCannotBeEditedAfterPayment() {
        TreatmentCourse TreatmentCourseRecord = createApprovedCourse();

        TreatmentSystem.recordPayment(
                TreatmentCourseRecord.getCourseID(), bd("40"));

        assertThrows(IllegalStateException.class, () ->
                TreatmentSystem.editTreatmentCourse(
                        TreatmentCourseRecord.getCourseID(),
                        "Revised treatment", 14));

        assertEquals(10,
                TreatmentCourseRecord.getTreatmentPlan().getEstimatedDuration());
        assertMoney("40.00",
                TreatmentCourseRecord.getTreatmentCost().getAmountPaid());
    }

    @Test
    public void treatmentEstimateCannotBeRecalculatedAfterPayment() {
        TreatmentCourse TreatmentCourseRecord = createApprovedCourse();

        TreatmentSystem.recordPayment(
                TreatmentCourseRecord.getCourseID(), bd("40"));

        assertThrows(IllegalStateException.class, () ->
                TreatmentSystem.estimateTreatmentCost(
                        TreatmentCourseRecord.getCourseID(), bd("500"), bd("0")));

        assertMoney("400.00",
                TreatmentCourseRecord.getTreatmentCost().getEstimatedCost());
        assertMoney("40.00",
                TreatmentCourseRecord.getTreatmentCost().getAmountPaid());
        assertEquals("Partially Paid",
                TreatmentCourseRecord.getTreatmentCost().getPaymentStatus());
    }

    @Test
    public void treatmentEstimateCannotBeInvalidatedAfterPayment() {
        TreatmentCourse TreatmentCourseRecord = createApprovedCourse();

        TreatmentSystem.recordPayment(
                TreatmentCourseRecord.getCourseID(), bd("40"));

        assertThrows(IllegalStateException.class, () ->
                TreatmentCourseRecord.getTreatmentCost().invalidateEstimate());

        assertTrue(TreatmentCourseRecord.getTreatmentCost().isEstimateAvailable());
        assertMoney("40.00",
                TreatmentCourseRecord.getTreatmentCost().getAmountPaid());
        assertEquals("Partially Paid",
                TreatmentCourseRecord.getTreatmentCost().getPaymentStatus());
    }

    @Test
    public void treatmentCanStartOnlyAfterApproval() {
        TreatmentCourse TreatmentCourseRecord = createApprovedCourse();
        TreatmentSystem.startTreatment(TreatmentCourseRecord.getCourseID());
        assertEquals(CourseStatus.IN_PROGRESS, TreatmentCourseRecord.getCourseStatus());
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.startTreatment(TreatmentCourseRecord.getCourseID()));
    }

    @Test
    public void treatmentCourseCanBeCancelled() {
        TreatmentCourse TreatmentCourseRecord = createApprovedCourse();
        TreatmentSystem.cancelTreatmentCourse(TreatmentCourseRecord.getCourseID());
        assertEquals(CourseStatus.CANCELLED, TreatmentCourseRecord.getCourseStatus());
    }

    @Test
    public void restartCourseAppliesPositiveFeeAndReturnsToPlanning() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("100"), bd("0"));
        TreatmentSystem.cancelTreatmentCourse(TreatmentCourseRecord.getCourseID());
        TreatmentSystem.restartTreatmentCourse(TreatmentCourseRecord.getCourseID(), bd("35"));
        assertEquals(CourseStatus.PLANNING, TreatmentCourseRecord.getCourseStatus());
        assertMoney("135.00", TreatmentCourseRecord.getTreatmentCost().getEstimatedCost());
        assertMoney("35.00", TreatmentCourseRecord.getTreatmentCost().getRestartFee());
    }

    @Test
    public void restartRejectsZeroOrNegativeFee() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.cancelTreatmentCourse(TreatmentCourseRecord.getCourseID());
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.restartTreatmentCourse(TreatmentCourseRecord.getCourseID(), bd("0")));
        assertThrows(IllegalArgumentException.class, () -> TreatmentSystem.restartTreatmentCourse(TreatmentCourseRecord.getCourseID(), bd("-5")));
    }

    @Test
    public void completedCourseRecordsFinalCostAndDate() {
        TreatmentCourse TreatmentCourseRecord = createApprovedCourse();
        TreatmentSystem.completeTreatmentCourse(TreatmentCourseRecord.getCourseID(), bd("450"));
        assertEquals(CourseStatus.COMPLETED, TreatmentCourseRecord.getCourseStatus());
        assertNotNull(TreatmentCourseRecord.getActualEndDate());
        assertMoney("450.00", TreatmentCourseRecord.getTreatmentCost().getFinalCost());
        TreatmentConstraints.checkTreatmentCourseInvariant(TreatmentCourseRecord);
    }

    @Test
    public void completionWithoutFinalCostIsRejected() {
        TreatmentCourse TreatmentCourseRecord = createApprovedCourse();
        assertThrows(IllegalStateException.class, TreatmentCourseRecord::completeCourse);
    }

    @Test
    public void repeatPrescriptionCreatesNewPrescriptionForSameMedicine() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        Prescription OriginalPrescription = TreatmentSystem.createPrescription(
                TreatmentCourseRecord.getCourseID(), ContactPractitioner.getPractitionerID(), "Medicine A", true);
        Prescription RepeatedPrescription = TreatmentSystem.generateRepeatPrescription(
                TreatmentCourseRecord.getCourseID(), OriginalPrescription.getPrescriptionID());
        assertEquals(2, TreatmentCourseRecord.getPrescriptions().size());
        assertEquals(OriginalPrescription.getMedicationDetails(), RepeatedPrescription.getMedicationDetails());
    }

    @Test
    public void nonRepeatablePrescriptionCannotBeRepeated() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        Prescription PrescriptionRecord = TreatmentSystem.createPrescription(
                TreatmentCourseRecord.getCourseID(), ContactPractitioner.getPractitionerID(), "Medicine B", false);
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.generateRepeatPrescription(
                TreatmentCourseRecord.getCourseID(), PrescriptionRecord.getPrescriptionID()));
    }

    @Test
    public void suspendedOrCancelledPrescriptionCannotBeRepeated() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        Prescription PrescriptionRecord = TreatmentSystem.createPrescription(
                TreatmentCourseRecord.getCourseID(), ContactPractitioner.getPractitionerID(), "Medicine C", true);
        TreatmentSystem.suspendPrescription(TreatmentCourseRecord.getCourseID(), PrescriptionRecord.getPrescriptionID());
        assertEquals(PrescriptionStatus.SUSPENDED, PrescriptionRecord.getPrescriptionStatus());
        assertThrows(IllegalStateException.class, () -> TreatmentSystem.generateRepeatPrescription(
                TreatmentCourseRecord.getCourseID(), PrescriptionRecord.getPrescriptionID()));
        TreatmentSystem.cancelPrescription(TreatmentCourseRecord.getCourseID(), PrescriptionRecord.getPrescriptionID());
        assertEquals(PrescriptionStatus.CANCELLED, PrescriptionRecord.getPrescriptionStatus());
    }

    @Test
    public void notificationCanBeSentToPatient() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        Notification NotificationRecord = TreatmentSystem.sendNotification(
                TreatmentCourseRecord.getCourseID(), "Patient treatment update", PatientRecord, null);
        assertEquals(NotificationStatus.SENT, NotificationRecord.getNotificationStatus());
        assertEquals("Patient", NotificationRecord.getRecipientType());
        TreatmentConstraints.checkNotificationInvariant(NotificationRecord);
    }

    @Test
    public void notificationCanBeSentToAssignedPractitioner() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        Notification NotificationRecord = TreatmentSystem.sendNotification(
                TreatmentCourseRecord.getCourseID(), "Practitioner treatment update", null, ContactPractitioner);
        assertEquals(NotificationStatus.SENT, NotificationRecord.getNotificationStatus());
        assertEquals("Practitioner", NotificationRecord.getRecipientType());
        TreatmentConstraints.checkNotificationInvariant(NotificationRecord);
    }

    @Test
    public void notificationRejectsZeroOrTwoRecipients() {
        assertThrows(IllegalArgumentException.class, () -> new Notification(1, "No recipient", null, null));
        assertThrows(IllegalArgumentException.class, () -> new Notification(2, "Two recipients", PatientRecord, ContactPractitioner));
    }

    @Test
    public void treatmentAndInsuranceInvariantsAreEnforced() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentConstraints.checkTreatmentCourseInvariant(TreatmentCourseRecord);
        TreatmentConstraints.checkTreatmentPlanInvariant(TreatmentCourseRecord.getTreatmentPlan());
        TreatmentConstraints.checkTreatmentCostInvariant(TreatmentCourseRecord.getTreatmentCost());
        TreatmentConstraints.checkInsurancePolicyInvariant(ValidInsurancePolicy);
        assertThrows(IllegalArgumentException.class, () -> new InsurancePolicy(4004, "POL-BAD", bd("-1"),
                LocalDate.now().plusDays(2), "Active", bd("0"), PatientRecord, InsuranceProviderRecord));
        assertThrows(IllegalArgumentException.class, () -> new InsurancePolicy(4005, "POL-BAD-SURCHARGE", bd("100"),
                LocalDate.now().plusDays(2), "Active", bd("-1"), PatientRecord, InsuranceProviderRecord));
        assertThrows(IllegalArgumentException.class, () -> TreatmentCourseRecord.getTreatmentCost()
                .calculateInsuranceCoverage(bd("100"), bd("-1")));
    }

    @Test
    public void bridgePatternDeliversConsultationInHouse() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        String DeliveryResult = TreatmentSystem.provideTreatmentService(TreatmentCourseRecord.getCourseID(),
                new ConsultationService("Cardiology", bd("80"), new InHouseService("Outpatient Clinic", bd("0"))));
        assertTrue(DeliveryResult.contains("in-house"));
        assertEquals(1, TreatmentCourseRecord.getTreatmentServices().size());
    }

    @Test
    public void bridgePatternDeliversSameConsultationExternally() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        String DeliveryResult = TreatmentSystem.provideTreatmentService(TreatmentCourseRecord.getCourseID(),
                new ConsultationService("Cardiology", bd("80"), new ExternalHospitalService("City Specialist Hospital", bd("35"))));
        assertTrue(DeliveryResult.contains("City Specialist Hospital"));
        assertMoney("115.00", TreatmentCourseRecord.getTreatmentServices().get(0).getTotalServiceCharge());
    }

    @Test
    public void bridgePatternRequiresDeliveryImplementation() {
        assertThrows(IllegalArgumentException.class, () -> new ConsultationService("Cardiology", bd("80"), null));
        assertThrows(IllegalArgumentException.class, () -> new InHouseService("Clinic", bd("-1")));
    }

    private TreatmentCourse createCourse() {
        return TreatmentSystem.startTreatmentCourse(8001, PatientRecord.getPatientID(),
                List.of(ContactPractitioner.getPractitionerID()), ContactPractitioner.getPractitionerID(),
                new TreatmentPlan(6001, "Test treatment", 10), new TreatmentCost(7001));
    }

    private TreatmentCourse createApprovedCourse() {
        TreatmentCourse TreatmentCourseRecord = createCourse();
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), bd("400"), bd("0"));
        TreatmentSystem.confirmSelfPayment(TreatmentCourseRecord.getCourseID());
        TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID());
        return TreatmentCourseRecord;
    }

    private static BigDecimal bd(String Value) {
        return new BigDecimal(Value);
    }

    private static void assertMoney(String Expected, BigDecimal Actual) {
        assertEquals(0, new BigDecimal(Expected).compareTo(Actual));
    }
}
