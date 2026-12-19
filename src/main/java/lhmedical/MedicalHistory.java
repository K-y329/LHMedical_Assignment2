package lhmedical;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MedicalHistory {
    private final int HistoryId;
    private String Allergies;
    private String PreviousConditions;
    private String MedicalNotes;
    private Patient PatientRecord;

    public MedicalHistory(int HistoryId, String Allergies, String PreviousConditions, String MedicalNotes) {
        if (HistoryId <= 0) throw new IllegalArgumentException("History ID must be positive.");
        this.HistoryId = HistoryId;
        this.Allergies = clean(Allergies);
        this.PreviousConditions = clean(PreviousConditions);
        this.MedicalNotes = clean(MedicalNotes);
    }
    public int getHistoryID() { return HistoryId; }
    public String getAllergies() { return Allergies; }
    public String getPreviousConditions() { return PreviousConditions; }
    public String getMedicalNotes() { return MedicalNotes; }
    public Patient getPatient() { return PatientRecord; }
    void setPatient(Patient PatientRecord) { this.PatientRecord = PatientRecord; }

    public void updateHistory(String Allergies, String PreviousConditions, String MedicalNotes) {
        this.Allergies = clean(Allergies);
        this.PreviousConditions = clean(PreviousConditions);
        this.MedicalNotes = clean(MedicalNotes);
    }
    public boolean checkAllergies() { return !Allergies.isBlank() && !Allergies.equalsIgnoreCase("none"); }
    public List<String> retrieveMedicalHistory() {
        List<String> Details = new ArrayList<>();
        Details.add("Allergies: " + Allergies);
        Details.add("Previous conditions: " + PreviousConditions);
        Details.add("Medical notes: " + MedicalNotes);
        return Collections.unmodifiableList(Details);
    }
    private String clean(String Value) { return Value == null ? "" : Value.trim(); }
}
