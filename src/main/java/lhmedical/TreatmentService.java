package lhmedical;

import java.math.BigDecimal;

/** Abstraction in the Bridge Pattern: treatment type is separated from delivery method. */
public abstract class TreatmentService {
    private final String ServiceName;
    private final BigDecimal ServiceFee;
    private final IServiceImplementation Implementation;

    protected TreatmentService(String ServiceName, BigDecimal ServiceFee, IServiceImplementation Implementation) {
        if (ServiceName == null || ServiceName.isBlank()) throw new IllegalArgumentException("Service name is required.");
        if (ServiceFee == null || ServiceFee.signum() < 0) throw new IllegalArgumentException("Service fee cannot be negative.");
        if (Implementation == null) throw new IllegalArgumentException("A service implementation is required.");
        this.ServiceName = ServiceName.trim();
        this.ServiceFee = ServiceFee;
        this.Implementation = Implementation;
    }
    public String getServiceName() { return ServiceName; }
    public BigDecimal getServiceFee() { return ServiceFee; }
    public IServiceImplementation getImplementation() { return Implementation; }
    public BigDecimal getTotalServiceCharge() { return ServiceFee.add(Implementation.getAdditionalFee()); }
    public String provideService() { return Implementation.deliverService(ServiceName); }
}
