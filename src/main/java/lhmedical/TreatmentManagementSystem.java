package lhmedical;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Coordinates the treatment-course use case while delegating data and behaviour to domain classes. */
public class TreatmentManagementSystem {
    private final String SystemName;
    private final Map<Integer, Patient> Patients = new LinkedHashMap<>();
    private final Map<Integer, Practitioner> Practitioners = new LinkedHashMap<>();
    private final Map<Integer, InsuranceProvider> InsuranceProviders = new LinkedHashMap<>();
    private final Map<Integer, InsurancePolicy> InsurancePolicies = new LinkedHashMap<>();
    private final Map<Integer, TreatmentCourse> TreatmentCourses = new LinkedHashMap<>();
    private final List<String> AppointmentRequests = new ArrayList<>();
    private int NextNotificationId = 1;
    private int NextPrescriptionId = 1;

    public TreatmentManagementSystem(String SystemName) {
        if (SystemName == null || SystemName.isBlank()) throw new IllegalArgumentException("System name is required.");
        this.SystemName = SystemName.trim();
    }
    public String getSystemName() { return SystemName; }
    public List<Patient> getPatients() { return Collections.unmodifiableList(new ArrayList<>(Patients.values())); }
    public List<Practitioner> getPractitioners() { return Collections.unmodifiableList(new ArrayList<>(Practitioners.values())); }
    public List<TreatmentCourse> getTreatmentCourses() { return Collections.unmodifiableList(new ArrayList<>(TreatmentCourses.values())); }
    public List<String> getAppointmentRequests() { return Collections.unmodifiableList(AppointmentRequests); }

    public void registerPatient(Patient PatientRecord) {
        if (PatientRecord == null) throw new IllegalArgumentException("Patient cannot be null.");
        if (Patients.containsKey(PatientRecord.getPatientID())) throw new IllegalArgumentException("Patient ID already exists.");
        Patients.put(PatientRecord.getPatientID(), PatientRecord);
    }
    public void registerPractitioner(Practitioner AssignedPractitioner) {
        if (AssignedPractitioner == null) throw new IllegalArgumentException("Practitioner cannot be null.");
        if (Practitioners.containsKey(AssignedPractitioner.getPractitionerID())) throw new IllegalArgumentException("Practitioner ID already exists.");
        Practitioners.put(AssignedPractitioner.getPractitionerID(), AssignedPractitioner);
    }
    public void registerInsuranceProvider(InsuranceProvider InsuranceProviderRecord) {
        if (InsuranceProviderRecord == null) throw new IllegalArgumentException("Insurance provider cannot be null.");
        if (InsuranceProviders.containsKey(InsuranceProviderRecord.getProviderID())) throw new IllegalArgumentException("Insurance provider ID already exists.");
        InsuranceProviders.put(InsuranceProviderRecord.getProviderID(), InsuranceProviderRecord);
    }
    public void registerInsurancePolicy(InsurancePolicy InsurancePolicyRecord) {
        if (InsurancePolicyRecord == null) throw new IllegalArgumentException("Insurance policy cannot be null.");
        if (InsurancePolicies.containsKey(InsurancePolicyRecord.getPolicyID())) throw new IllegalArgumentException("Insurance policy ID already exists.");
        if (!Patients.containsKey(InsurancePolicyRecord.getPatient().getPatientID())) throw new IllegalArgumentException("Policy patient must be registered first.");
        if (!InsuranceProviders.containsKey(InsurancePolicyRecord.getProvider().getProviderID())) throw new IllegalArgumentException("Policy provider must be registered first.");
        InsurancePolicies.put(InsurancePolicyRecord.getPolicyID(), InsurancePolicyRecord);
        InsurancePolicyRecord.getPatient().addInsurancePolicy(InsurancePolicyRecord);
        InsurancePolicyRecord.getProvider().addPolicy(InsurancePolicyRecord);
    }

    public String requestAppointment(int PatientId, boolean Online) {
        Patient PatientRecord = requirePatient(PatientId);
        String Channel = Online ? "online" : "walk-in";
        String Confirmation = "Appointment request for " + PatientRecord.getFullName() + " received via " + Channel + ".";
        AppointmentRequests.add(Confirmation);
        return Confirmation;
    }

    public MedicalHistory openPatientRecord(int PatientId) {
        Patient PatientRecord = requirePatient(PatientId);
        if (PatientRecord.getMedicalHistory() == null) throw new IllegalStateException("No medical history is available for this patient.");
        return PatientRecord.getMedicalHistory();
    }

    public TreatmentCourse startTreatmentCourse(int CourseId, int PatientId, List<Integer> PractitionerIDs,
                                                int ContactPractitionerId, TreatmentPlan CoursePlan, TreatmentCost CourseCost) {
        if (TreatmentCourses.containsKey(CourseId)) throw new IllegalArgumentException("Treatment course ID already exists.");
        Patient PatientRecord = requirePatient(PatientId);
        if (PractitionerIDs == null || PractitionerIDs.isEmpty()) throw new IllegalArgumentException("At least one practitioner must be assigned.");
        if (CoursePlan == null || CourseCost == null) throw new IllegalArgumentException("A treatment plan and treatment-cost record are required.");
        List<Practitioner> Assigned = new ArrayList<>();
        for (Integer PractitionerId : PractitionerIDs) {
            if (PractitionerId == null) throw new IllegalArgumentException("Practitioner ID cannot be null.");
            Practitioner Resolved = requirePractitioner(PractitionerId);
            if (!Assigned.contains(Resolved)) Assigned.add(Resolved);
        }
        Practitioner Contact = requirePractitioner(ContactPractitionerId);
        if (!Assigned.contains(Contact)) throw new IllegalArgumentException("Contact practitioner must be included in the assigned practitioners.");
        TreatmentCourse TreatmentCourseRecord = new TreatmentCourse(CourseId, PatientRecord, LocalDate.now());
        for (Practitioner AssignedPractitioner : Assigned) TreatmentCourseRecord.assignPractitioner(AssignedPractitioner);
        TreatmentCourseRecord.assignContactPractitioner(Contact);
        TreatmentCourseRecord.setTreatmentPlan(CoursePlan);
        TreatmentCourseRecord.setTreatmentCost(CourseCost);
        TreatmentConstraints.checkTreatmentCourseInvariant(TreatmentCourseRecord);
        PatientRecord.addTreatmentCourse(TreatmentCourseRecord);
        TreatmentCourses.put(CourseId, TreatmentCourseRecord);
        return TreatmentCourseRecord;
    }

    public void assignAdditionalPractitioner(int CourseId, int PractitionerId) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        TreatmentCourseRecord.assignPractitioner(requirePractitioner(PractitionerId));
        TreatmentConstraints.checkTreatmentCourseInvariant(TreatmentCourseRecord);
    }

    public BigDecimal estimateTreatmentCost(int CourseId, BigDecimal BaseCost, BigDecimal AdditionalCosts) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        if (BaseCost == null || AdditionalCosts == null) {
            throw new IllegalArgumentException("Base and additional costs are required.");
        }
        BigDecimal ServiceCharges = TreatmentCourseRecord.getTreatmentServices().stream()
                .map(TreatmentService::getTotalServiceCharge)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        TreatmentCourseRecord.getTreatmentCost().calculateEstimatedCost(BaseCost, AdditionalCosts.add(ServiceCharges));
        return TreatmentCourseRecord.getTreatmentCost().getEstimatedCost();
    }

    /** Returns false and records a denial when the policy is not valid. */
    public boolean requestInsuranceApproval(int CourseId, int PolicyId) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        InsurancePolicy InsurancePolicyRecord = InsurancePolicies.get(PolicyId);
        if (InsurancePolicyRecord == null) throw new IllegalArgumentException("Insurance policy was not found.");
        TreatmentCost CourseCost = TreatmentCourseRecord.getTreatmentCost();
        if (!CourseCost.isEstimateAvailable()) throw new IllegalStateException("A current treatment-cost estimate is required before requesting insurance approval.");
        if (CourseCost.getCostApprovalStatus() != CostApprovalStatus.PENDING) throw new IllegalStateException("Insurance approval cannot be requested after the cost decision is closed.");
        if (InsurancePolicyRecord.getPatient() != TreatmentCourseRecord.getPatient()) throw new IllegalArgumentException("Insurance policy does not belong to this patient.");
        CourseCost.setInsurancePolicy(InsurancePolicyRecord);
        if (!InsurancePolicyRecord.checkPolicyValidity()) {
            TreatmentCourseRecord.getTreatmentCost().recordInsuranceDecision(InsuranceApprovalStatus.DENIED);
            return false;
        }
        TreatmentCourseRecord.getTreatmentCost().markInsurancePending();
        return true;
    }

    public void processInsuranceDecision(int CourseId, InsuranceApprovalStatus Decision) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        TreatmentCost CourseCost = TreatmentCourseRecord.getTreatmentCost();
        InsurancePolicy InsurancePolicyRecord = CourseCost.getInsurancePolicy();
        if (InsurancePolicyRecord == null) throw new IllegalStateException("No insurance policy has been selected.");
        if (CourseCost.getInsuranceApprovalStatus() != InsuranceApprovalStatus.PENDING) {
            throw new IllegalStateException("An insurance decision is not currently pending.");
        }
        if (Decision == InsuranceApprovalStatus.APPROVED) {
            if (!InsurancePolicyRecord.checkPolicyValidity()) throw new IllegalStateException("An invalid policy cannot be approved.");
            CourseCost.recordInsuranceDecision(InsuranceApprovalStatus.APPROVED);
            CourseCost.calculateInsuranceCoverage(InsurancePolicyRecord.getCoverageLimit(), InsurancePolicyRecord.getAdditionalSurcharge());
        } else if (Decision == InsuranceApprovalStatus.DENIED) {
            CourseCost.recordInsuranceDecision(InsuranceApprovalStatus.DENIED);
        } else {
            throw new IllegalArgumentException("The insurance decision must be Approved or Denied.");
        }
    }

    public void handleInsuranceDenial(int CourseId, boolean AcceptsSelfPayment) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        TreatmentCost CourseCost = TreatmentCourseRecord.getTreatmentCost();
        if (CourseCost.getInsuranceApprovalStatus() != InsuranceApprovalStatus.DENIED) {
            throw new IllegalStateException("This treatment does not have a recorded insurance denial.");
        }
        if (AcceptsSelfPayment) CourseCost.setSelfPayAfterInsuranceDenial();
        else TreatmentCourseRecord.markNotApproved();
    }

    public void confirmSelfPayment(int CourseId) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        if (TreatmentCourseRecord.getTreatmentCost().getInsuranceApprovalStatus() == InsuranceApprovalStatus.PENDING) {
            throw new IllegalStateException("Insurance decision is still pending.");
        }
        if (TreatmentCourseRecord.getTreatmentCost().getInsuranceApprovalStatus() == InsuranceApprovalStatus.DENIED) {
            TreatmentCourseRecord.getTreatmentCost().setSelfPayAfterInsuranceDenial();
        } else {
            TreatmentCourseRecord.getTreatmentCost().recordInsuranceDecision(InsuranceApprovalStatus.NOT_REQUIRED);
            TreatmentCourseRecord.getTreatmentCost().setSelfPayAfterInsuranceDenial();
        }
    }

    public void approveTreatmentCost(int CourseId) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        TreatmentCost CourseCost = TreatmentCourseRecord.getTreatmentCost();
        if (CourseCost.getCostApprovalStatus() != CostApprovalStatus.PENDING) throw new IllegalStateException("Only a pending treatment-cost decision can be approved.");
        if (!CourseCost.isEstimateAvailable()) throw new IllegalStateException("A current treatment-cost estimate is required before approval.");
        if (CourseCost.getInsuranceApprovalStatus() == InsuranceApprovalStatus.PENDING) {
            throw new IllegalStateException("Insurance decision must be completed before cost approval.");
        }
        if (CourseCost.getInsuranceApprovalStatus() == InsuranceApprovalStatus.DENIED && !CourseCost.isSelfPayConfirmed()) {
            throw new IllegalStateException("Patient must accept self-payment after insurance denial.");
        }
        CourseCost.approveCost();
        TreatmentCourseRecord.getTreatmentPlan().approvePlan();
        TreatmentCourseRecord.markReady();
    }

    public void rejectTreatmentCost(int CourseId) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        TreatmentCost CourseCost = TreatmentCourseRecord.getTreatmentCost();
        if (!CourseCost.isEstimateAvailable()) throw new IllegalStateException("A current treatment-cost estimate is required before rejection.");
        if (CourseCost.getCostApprovalStatus() != CostApprovalStatus.PENDING) throw new IllegalStateException("Only a pending treatment-cost decision can be rejected.");
        if (CourseCost.getInsuranceApprovalStatus() == InsuranceApprovalStatus.PENDING) throw new IllegalStateException("Insurance decision must be completed before cost rejection.");
        CourseCost.rejectCost();
        TreatmentCourseRecord.markNotApproved();
    }

    public void recordPayment(int CourseId, BigDecimal Amount) {
        requireCourse(CourseId).getTreatmentCost().recordPayment(Amount);
    }

    public void editTreatmentCourse(int CourseId, String Description, int DurationDays) {
        requireCourse(CourseId).updatePlan(Description, DurationDays);
    }

    public void cancelTreatmentCourse(int CourseId) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        TreatmentCourseRecord.cancelCourse();
        TreatmentCourseRecord.getTreatmentCost().resetApproval();
    }

    public void restartTreatmentCourse(int CourseId, BigDecimal RestartFee) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        if (TreatmentCourseRecord.getCourseStatus() != CourseStatus.CANCELLED && TreatmentCourseRecord.getCourseStatus() != CourseStatus.COMPLETED) {
            throw new IllegalStateException("Only a completed or cancelled course can be restarted.");
        }
        if (RestartFee == null || RestartFee.signum() <= 0) throw new IllegalArgumentException("Restart fee must be greater than zero.");
        TreatmentCourseRecord.getTreatmentCost().calculateRestartFee(RestartFee);
        TreatmentCourseRecord.restartCourse();
    }

    public void startTreatment(int CourseId) {
        requireCourse(CourseId).markInProgress();
    }

    public void completeTreatmentCourse(int CourseId, BigDecimal FinalCost) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        if (TreatmentCourseRecord.getCourseStatus() != CourseStatus.READY && TreatmentCourseRecord.getCourseStatus() != CourseStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only an approved treatment course can be completed.");
        }
        TreatmentCourseRecord.getTreatmentCost().recordFinalCost(FinalCost);
        TreatmentCourseRecord.completeCourse();
    }

    public Notification sendNotification(int CourseId, String Message, Patient PatientRecipient, Practitioner PractitionerRecipient) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        Notification NotificationRecord = new Notification(NextNotificationId++, Message, PatientRecipient, PractitionerRecipient);
        TreatmentCourseRecord.addNotification(NotificationRecord);
        NotificationRecord.sendNotification();
        return NotificationRecord;
    }

    public String provideTreatmentService(int CourseId, TreatmentService TreatmentServiceRecord) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        if (TreatmentCourseRecord.getCourseStatus() == CourseStatus.CANCELLED || TreatmentCourseRecord.getCourseStatus() == CourseStatus.NOT_APPROVED) {
            throw new IllegalStateException("A cancelled or unapproved course cannot receive a service.");
        }
        TreatmentCourseRecord.addTreatmentService(TreatmentServiceRecord);
        return TreatmentServiceRecord.provideService();
    }

    public Prescription createPrescription(int CourseId, int PractitionerId, String MedicationDetails, boolean Repeatable) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        Practitioner AssignedPractitioner = requirePractitioner(PractitionerId);
        Prescription PrescriptionRecord = new Prescription(NextPrescriptionId++, MedicationDetails, Repeatable, TreatmentCourseRecord, AssignedPractitioner);
        TreatmentCourseRecord.addPrescription(PrescriptionRecord);
        AssignedPractitioner.addIssuedPrescription(PrescriptionRecord);
        return PrescriptionRecord;
    }

    public Prescription generateRepeatPrescription(int CourseId, int OriginalPrescriptionId) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        Prescription Original = TreatmentCourseRecord.getPrescriptions().stream()
                .filter(PrescriptionItem -> PrescriptionItem.getPrescriptionID() == OriginalPrescriptionId)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Prescription was not found for this course."));
        Original.generateRepeatPrescription();
        return createPrescription(CourseId, Original.getIssuingPractitioner(), Original.getMedicationDetails(), true);
    }

    private Prescription createPrescription(int CourseId, Practitioner AssignedPractitioner, String MedicationDetails, boolean Repeatable) {
        TreatmentCourse TreatmentCourseRecord = requireCourse(CourseId);
        Prescription PrescriptionRecord = new Prescription(NextPrescriptionId++, MedicationDetails, Repeatable, TreatmentCourseRecord, AssignedPractitioner);
        TreatmentCourseRecord.addPrescription(PrescriptionRecord);
        AssignedPractitioner.addIssuedPrescription(PrescriptionRecord);
        return PrescriptionRecord;
    }

    public void suspendPrescription(int CourseId, int PrescriptionId) {
        findPrescription(requireCourse(CourseId), PrescriptionId).suspendPrescription();
    }
    public void cancelPrescription(int CourseId, int PrescriptionId) {
        findPrescription(requireCourse(CourseId), PrescriptionId).cancelPrescription();
    }

    public BigDecimal displayEstimatedCost(int CourseId) { return requireCourse(CourseId).getTreatmentCost().getEstimatedCost(); }
    public String displayPatientDetails(int PatientId) {
        Patient PatientRecord = requirePatient(PatientId);
        return "Patient ID: " + PatientRecord.getPatientID() + " | Name: " + PatientRecord.getFullName()
                + " | DOB: " + PatientRecord.getDateOfBirth() + " | Contact: " + PatientRecord.getContactNumber();
    }

    public TreatmentCourse findTreatmentCourse(int CourseId) { return requireCourse(CourseId); }
    public Patient findPatient(int PatientId) { return requirePatient(PatientId); }

    private Patient requirePatient(int Id) {
        Patient Value = Patients.get(Id);
        if (Value == null) throw new IllegalArgumentException("Patient " + Id + " was not found.");
        return Value;
    }
    private Practitioner requirePractitioner(int Id) {
        Practitioner Value = Practitioners.get(Id);
        if (Value == null) throw new IllegalArgumentException("Practitioner " + Id + " was not found.");
        return Value;
    }
    private TreatmentCourse requireCourse(int Id) {
        TreatmentCourse Value = TreatmentCourses.get(Id);
        if (Value == null) throw new IllegalArgumentException("Treatment course " + Id + " was not found.");
        return Value;
    }
    private Prescription findPrescription(TreatmentCourse TreatmentCourseRecord, int Id) {
        return TreatmentCourseRecord.getPrescriptions().stream().filter(PrescriptionItem -> PrescriptionItem.getPrescriptionID() == Id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Prescription " + Id + " was not found."));
    }
}
