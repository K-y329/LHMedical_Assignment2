package lhmedical;

import java.math.BigDecimal;

public class MedicationService extends TreatmentService {
    private final String MedicationName;
    public MedicationService(String MedicationName, BigDecimal ServiceFee, IServiceImplementation Implementation) {
        super("Medication service", ServiceFee, Implementation);
        if (MedicationName == null || MedicationName.isBlank()) throw new IllegalArgumentException("Medication name is required.");
        this.MedicationName = MedicationName.trim();
    }
    public String getMedicationName() { return MedicationName; }
}
