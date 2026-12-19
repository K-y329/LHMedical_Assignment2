package lhmedical;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patient {
    private final int PatientId;
    private String FullName;
    private LocalDate DateOfBirth;
    private String ContactNumber;
    private MedicalHistory MedicalHistory;
    private final List<TreatmentCourse> TreatmentCourses = new ArrayList<>();
    private final List<InsurancePolicy> InsurancePolicies = new ArrayList<>();

    public Patient(int PatientId, String FullName, LocalDate DateOfBirth, String ContactNumber) {
        if (PatientId <= 0) throw new IllegalArgumentException("Patient ID must be positive.");
        this.PatientId = PatientId;
        this.FullName = validateFullName(FullName);
        this.DateOfBirth = validateDateOfBirth(DateOfBirth);
        this.ContactNumber = validateContactNumber(ContactNumber);
    }

    public int getPatientID() { return PatientId; }
    public String getFullName() { return FullName; }
    public LocalDate getDateOfBirth() { return DateOfBirth; }
    public String getContactNumber() { return ContactNumber; }
    public MedicalHistory getMedicalHistory() { return MedicalHistory; }
    public List<TreatmentCourse> getTreatmentCourses() { return Collections.unmodifiableList(TreatmentCourses); }
    public List<InsurancePolicy> getInsurancePolicies() { return Collections.unmodifiableList(InsurancePolicies); }

    public void updateDetails(String FullName, LocalDate DateOfBirth, String ContactNumber) {
        // Validate every new value before changing the object, so a failed update is atomic.
        String ValidatedFullName = validateFullName(FullName);
        LocalDate ValidatedDateOfBirth = validateDateOfBirth(DateOfBirth);
        String ValidatedContactNumber = validateContactNumber(ContactNumber);

        this.FullName = ValidatedFullName;
        this.DateOfBirth = ValidatedDateOfBirth;
        this.ContactNumber = ValidatedContactNumber;
    }

    public void setMedicalHistory(MedicalHistory MedicalHistory) {
        if (MedicalHistory == null) throw new IllegalArgumentException("Medical history cannot be null.");
        if (this.MedicalHistory != null && this.MedicalHistory != MedicalHistory) {
            throw new IllegalStateException("A patient can have only one medical history record.");
        }
        this.MedicalHistory = MedicalHistory;
        MedicalHistory.setPatient(this);
    }

    public void addTreatmentCourse(TreatmentCourse TreatmentCourseRecord) {
        if (TreatmentCourseRecord == null) throw new IllegalArgumentException("Treatment course cannot be null.");
        if (!TreatmentCourses.contains(TreatmentCourseRecord)) TreatmentCourses.add(TreatmentCourseRecord);
    }

    public void addInsurancePolicy(InsurancePolicy InsurancePolicyRecord) {
        if (InsurancePolicyRecord == null) throw new IllegalArgumentException("Insurance policy cannot be null.");
        if (!InsurancePolicies.contains(InsurancePolicyRecord)) InsurancePolicies.add(InsurancePolicyRecord);
    }

    private static String validateFullName(String Value) {
        if (Value == null || Value.isBlank()) throw new IllegalArgumentException("Patient name is required.");
        return Value.trim();
    }

    private static LocalDate validateDateOfBirth(LocalDate Value) {
        if (Value == null || Value.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth must not be in the future.");
        }
        return Value;
    }

    private static String validateContactNumber(String Value) {
        if (Value == null || Value.isBlank()) throw new IllegalArgumentException("Contact number is required.");
        return Value.trim();
    }
}
