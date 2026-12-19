package lhmedical;

import java.math.BigDecimal;

/** Concrete Bridge implementor for services delivered by an external hospital. */
public class ExternalHospitalService implements IServiceImplementation {
    private final String HospitalName;
    private final BigDecimal AdditionalFee;

    public ExternalHospitalService(String HospitalName, BigDecimal AdditionalFee) {
        if (HospitalName == null || HospitalName.isBlank()) throw new IllegalArgumentException("External hospital name is required.");
        if (AdditionalFee == null || AdditionalFee.signum() < 0) throw new IllegalArgumentException("Additional fee cannot be negative.");
        this.HospitalName = HospitalName.trim();
        this.AdditionalFee = AdditionalFee;
    }
    public String getHospitalName() { return HospitalName; }
    @Override public String deliverService(String ServiceName) {
        return ServiceName + " delivered by external hospital " + HospitalName + ".";
    }
    @Override public BigDecimal getAdditionalFee() { return AdditionalFee; }
}
