package lhmedical;

import java.math.BigDecimal;

public class VaccinationService extends TreatmentService {
    private final String VaccineName;
    public VaccinationService(String VaccineName, BigDecimal ServiceFee, IServiceImplementation Implementation) {
        super("Vaccination service", ServiceFee, Implementation);
        if (VaccineName == null || VaccineName.isBlank()) throw new IllegalArgumentException("Vaccine name is required.");
        this.VaccineName = VaccineName.trim();
    }
    public String getVaccineName() { return VaccineName; }
}
