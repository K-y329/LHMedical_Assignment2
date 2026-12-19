package lhmedical;

import java.math.BigDecimal;

public class SurgicalTreatment extends TreatmentService {
    private final String OperationType;
    private final boolean SurgicalEquipmentRequired;
    public SurgicalTreatment(String OperationType, boolean SurgicalEquipmentRequired, BigDecimal ServiceFee,
                             IServiceImplementation Implementation) {
        super("Surgical treatment", ServiceFee, Implementation);
        if (OperationType == null || OperationType.isBlank()) throw new IllegalArgumentException("Operation type is required.");
        this.OperationType = OperationType.trim();
        this.SurgicalEquipmentRequired = SurgicalEquipmentRequired;
    }
    public String getOperationType() { return OperationType; }
    public boolean isSurgicalEquipmentRequired() { return SurgicalEquipmentRequired; }
}
