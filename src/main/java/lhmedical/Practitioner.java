package lhmedical;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Practitioner {
    private final int PractitionerId;
    private String FullName;
    private String Specialisation;
    private String ContactNumber;
    private final List<TreatmentCourse> AssignedCourses = new ArrayList<>();
    private final List<Prescription> IssuedPrescriptions = new ArrayList<>();

    public Practitioner(int PractitionerId, String FullName, String Specialisation, String ContactNumber) {
        if (PractitionerId <= 0) throw new IllegalArgumentException("Practitioner ID must be positive.");
        this.PractitionerId = PractitionerId;
        setFullName(FullName);
        setSpecialisation(Specialisation);
        setContactNumber(ContactNumber);
    }

    public int getPractitionerID() { return PractitionerId; }
    public String getFullName() { return FullName; }
    public String getSpecialisation() { return Specialisation; }
    public String getContactNumber() { return ContactNumber; }
    public List<TreatmentCourse> getAssignedCourses() { return Collections.unmodifiableList(AssignedCourses); }
    public List<Prescription> getIssuedPrescriptions() { return Collections.unmodifiableList(IssuedPrescriptions); }

    void addAssignedCourse(TreatmentCourse TreatmentCourseRecord) {
        if (!AssignedCourses.contains(TreatmentCourseRecord)) AssignedCourses.add(TreatmentCourseRecord);
    }
    void addIssuedPrescription(Prescription PrescriptionRecord) {
        if (!IssuedPrescriptions.contains(PrescriptionRecord)) IssuedPrescriptions.add(PrescriptionRecord);
    }
    private void setFullName(String Value) {
        if (Value == null || Value.isBlank()) throw new IllegalArgumentException("Practitioner name is required.");
        FullName = Value.trim();
    }
    private void setSpecialisation(String Value) {
        if (Value == null || Value.isBlank()) throw new IllegalArgumentException("Practitioner specialisation is required.");
        Specialisation = Value.trim();
    }
    private void setContactNumber(String Value) {
        if (Value == null || Value.isBlank()) throw new IllegalArgumentException("Practitioner contact number is required.");
        ContactNumber = Value.trim();
    }
}
