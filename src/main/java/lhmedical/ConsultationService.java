package lhmedical;

import java.math.BigDecimal;

public class ConsultationService extends TreatmentService {
    private final String ConsultationType;
    public ConsultationService(String ConsultationType, BigDecimal ServiceFee, IServiceImplementation Implementation) {
        super("Consultation service", ServiceFee, Implementation);
        if (ConsultationType == null || ConsultationType.isBlank()) throw new IllegalArgumentException("Consultation type is required.");
        this.ConsultationType = ConsultationType.trim();
    }
    public String getConsultationType() { return ConsultationType; }
}
