package lhmedical;

/** Implementor interface in the Bridge Pattern from Assignment 1. */
public interface IServiceImplementation {
    String deliverService(String ServiceName);
    java.math.BigDecimal getAdditionalFee();
}
