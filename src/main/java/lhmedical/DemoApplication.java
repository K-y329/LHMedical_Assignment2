package lhmedical;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Seeded console demonstration of the Manage Patient Treatment Course use case. */
public class DemoApplication {
    public static void main(String[] Args) {
        TreatmentManagementSystem TreatmentSystem = new TreatmentManagementSystem("LH Medical Treatment Management System");

        Patient PatientRecord = new Patient(1001, "Amina Khan", LocalDate.of(1995, 4, 12), "07123 456789");
        PatientRecord.setMedicalHistory(new MedicalHistory(5001, "Penicillin", "Asthma", "Patient reports mild seasonal symptoms."));
        Practitioner ContactPractitioner = new Practitioner(2001, "Dr Sarah Ahmed", "General Practitioner", "020 7000 1111");
        Practitioner Specialist = new Practitioner(2002, "Dr James Wilson", "Cardiology", "020 7000 2222");
        InsuranceProvider InsuranceProviderRecord = new InsuranceProvider(3001, "Example Health Cover", "020 7000 3333", "claims@example.test");
        InsurancePolicy InsurancePolicyRecord = new InsurancePolicy(4001, "POL-1001", new BigDecimal("1200.00"),
                LocalDate.now().plusMonths(8), "Active", new BigDecimal("25.00"), PatientRecord, InsuranceProviderRecord);

        TreatmentSystem.registerPatient(PatientRecord);
        TreatmentSystem.registerPractitioner(ContactPractitioner);
        TreatmentSystem.registerPractitioner(Specialist);
        TreatmentSystem.registerInsuranceProvider(InsuranceProviderRecord);
        TreatmentSystem.registerInsurancePolicy(InsurancePolicyRecord);

        TreatmentSystem.requestAppointment(PatientRecord.getPatientID(), true);
        System.out.println("PATIENT: " + TreatmentSystem.displayPatientDetails(PatientRecord.getPatientID()));
        System.out.println("MEDICAL HISTORY: " + TreatmentSystem.openPatientRecord(PatientRecord.getPatientID()).retrieveMedicalHistory());

        TreatmentPlan CoursePlan = new TreatmentPlan(6001, "Cardiology assessment and follow-up", 21);
        TreatmentCost CourseCost = new TreatmentCost(7001);
        TreatmentCourse TreatmentCourseRecord = TreatmentSystem.startTreatmentCourse(8001, PatientRecord.getPatientID(),
                List.of(ContactPractitioner.getPractitionerID()), ContactPractitioner.getPractitionerID(), CoursePlan, CourseCost);
        TreatmentSystem.assignAdditionalPractitioner(TreatmentCourseRecord.getCourseID(), Specialist.getPractitionerID());
        String Delivery = TreatmentSystem.provideTreatmentService(TreatmentCourseRecord.getCourseID(),
                new ConsultationService("Cardiology consultation", new BigDecimal("75.00"), new InHouseService("Outpatient Clinic", BigDecimal.ZERO)));
        System.out.println("SERVICE DELIVERY: " + Delivery);
        TreatmentSystem.estimateTreatmentCost(TreatmentCourseRecord.getCourseID(), new BigDecimal("850.00"), BigDecimal.ZERO);

        boolean PolicyValid = TreatmentSystem.requestInsuranceApproval(TreatmentCourseRecord.getCourseID(), InsurancePolicyRecord.getPolicyID());
        if (PolicyValid) TreatmentSystem.processInsuranceDecision(TreatmentCourseRecord.getCourseID(), InsuranceProviderRecord.returnInsuranceDecision(true));
        TreatmentSystem.approveTreatmentCost(TreatmentCourseRecord.getCourseID());
        TreatmentSystem.recordPayment(TreatmentCourseRecord.getCourseID(), new BigDecimal("25.00"));

        Prescription PrescriptionRecord = TreatmentSystem.createPrescription(TreatmentCourseRecord.getCourseID(), ContactPractitioner.getPractitionerID(),
                "Medication A - take as prescribed", true);
        TreatmentSystem.generateRepeatPrescription(TreatmentCourseRecord.getCourseID(), PrescriptionRecord.getPrescriptionID());
        TreatmentSystem.sendNotification(TreatmentCourseRecord.getCourseID(), "Your treatment plan has been approved.", PatientRecord, null);
        TreatmentSystem.completeTreatmentCourse(TreatmentCourseRecord.getCourseID(), new BigDecimal("925.00"));

        System.out.println("COURSE: " + TreatmentCourseRecord.getCourseID() + " | STATUS: " + TreatmentCourseRecord.getCourseStatus());
        System.out.println("ESTIMATED COST: GBP " + CourseCost.getEstimatedCost());
        System.out.println("INSURANCE COVER: GBP " + CourseCost.getInsuranceCoverageAmount());
        System.out.println("PATIENT PAYABLE: GBP " + CourseCost.getPatientPayableAmount());
        System.out.println("PAYMENT STATUS: " + CourseCost.getPaymentStatus());
        System.out.println("PRESCRIPTIONS: " + TreatmentCourseRecord.getPrescriptions().size());
        System.out.println("NOTIFICATIONS: " + TreatmentCourseRecord.getNotifications().size());
        System.out.println("ACTUAL COMPLETION DATE: " + TreatmentCourseRecord.getActualEndDate());
    }
}
