package lhmedical;

import java.math.BigDecimal;

/** Concrete Bridge implementor for services delivered using LHM resources. */
public class InHouseService implements IServiceImplementation {
    private final String HospitalArea;
    private final BigDecimal AdditionalFee;

    public InHouseService(String HospitalArea, BigDecimal AdditionalFee) {
        if (HospitalArea == null || HospitalArea.isBlank()) throw new IllegalArgumentException("Hospital area is required.");
        if (AdditionalFee == null || AdditionalFee.signum() < 0) throw new IllegalArgumentException("Additional fee cannot be negative.");
        this.HospitalArea = HospitalArea.trim();
        this.AdditionalFee = AdditionalFee;
    }
    public String getHospitalArea() { return HospitalArea; }
    @Override public String deliverService(String ServiceName) {
        return ServiceName + " delivered in-house at " + HospitalArea + ".";
    }
    @Override public BigDecimal getAdditionalFee() { return AdditionalFee; }
}
