package lhmedical;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TreatmentCost {
    private final int CostId;
    private BigDecimal EstimatedCost = BigDecimal.ZERO.setScale(2);
    private BigDecimal FinalCost = BigDecimal.ZERO.setScale(2);
    private BigDecimal RestartFee = BigDecimal.ZERO.setScale(2);
    private String PaymentStatus = "Unpaid";
    private CostApprovalStatus CostApprovalState = CostApprovalStatus.PENDING;
    private InsuranceApprovalStatus InsuranceApprovalState = InsuranceApprovalStatus.NOT_REQUIRED;
    private BigDecimal InsuranceCoverageAmount = BigDecimal.ZERO.setScale(2);
    private BigDecimal PatientPayableAmount = BigDecimal.ZERO.setScale(2);
    private BigDecimal AdditionalSurcharge = BigDecimal.ZERO.setScale(2);
    private BigDecimal AmountPaid = BigDecimal.ZERO.setScale(2);
    private boolean SelfPayConfirmed;
    private boolean FinalCostRecorded;
    private InsurancePolicy SelectedInsurancePolicy;
    private boolean EstimateAvailable;

    public TreatmentCost(int CostId) {
        if (CostId <= 0) throw new IllegalArgumentException("Cost ID must be positive.");
        this.CostId = CostId;
    }
    public int getCostID() { return CostId; }
    public BigDecimal getEstimatedCost() { return EstimatedCost; }
    public BigDecimal getFinalCost() { return FinalCost; }
    public BigDecimal getRestartFee() { return RestartFee; }
    public String getPaymentStatus() { return PaymentStatus; }
    public CostApprovalStatus getCostApprovalStatus() { return CostApprovalState; }
    public InsuranceApprovalStatus getInsuranceApprovalStatus() { return InsuranceApprovalState; }
    public BigDecimal getInsuranceCoverageAmount() { return InsuranceCoverageAmount; }
    public BigDecimal getPatientPayableAmount() { return PatientPayableAmount; }
    public BigDecimal getAdditionalSurcharge() { return AdditionalSurcharge; }
    public BigDecimal getAmountPaid() { return AmountPaid; }
    public boolean isSelfPayConfirmed() { return SelfPayConfirmed; }
    public boolean isFinalCostRecorded() { return FinalCostRecorded; }
    public InsurancePolicy getInsurancePolicy() { return SelectedInsurancePolicy; }
    public boolean isEstimateAvailable() { return EstimateAvailable; }
    public void setInsurancePolicy(InsurancePolicy InsurancePolicyRecord) { this.SelectedInsurancePolicy = InsurancePolicyRecord; }
    public void markInsurancePending() { InsuranceApprovalState = InsuranceApprovalStatus.PENDING; }

    public void calculateEstimatedCost(BigDecimal BaseCost, BigDecimal AdditionalCosts) {
        requireNonNegative(BaseCost, "Base cost");
        requireNonNegative(AdditionalCosts, "Additional costs");
        if (AmountPaid.signum() > 0) {
    throw new IllegalStateException(
        "A new estimate cannot replace a treatment cost after a payment has been recorded."
    );
}
        EstimatedCost = money(BaseCost.add(AdditionalCosts));
        PatientPayableAmount = EstimatedCost;
        InsuranceCoverageAmount = money(BigDecimal.ZERO);
        AdditionalSurcharge = money(BigDecimal.ZERO);
        CostApprovalState = CostApprovalStatus.PENDING;
        PaymentStatus = "Unpaid";
        // A restarted treatment course begins a new financial cycle.
        AmountPaid = money(BigDecimal.ZERO);
        SelfPayConfirmed = false;
        FinalCostRecorded = false;
        EstimateAvailable = true;
        SelectedInsurancePolicy = null;
        InsuranceApprovalState = InsuranceApprovalStatus.NOT_REQUIRED;
    }
    public void recordInsuranceDecision(InsuranceApprovalStatus Decision) {
        if (Decision == null) throw new IllegalArgumentException("Insurance decision is required.");
        InsuranceApprovalState = Decision;
    }
    public void calculateInsuranceCoverage(BigDecimal CoverageLimit, BigDecimal Surcharge) {
        requireNonNegative(CoverageLimit, "Coverage limit");
        requireNonNegative(Surcharge, "Surcharge");
        InsuranceCoverageAmount = money(EstimatedCost.min(CoverageLimit));
        AdditionalSurcharge = money(Surcharge);
        PatientPayableAmount = money(EstimatedCost.subtract(InsuranceCoverageAmount).add(AdditionalSurcharge));
    }
    public void setSelfPayAfterInsuranceDenial() {
        SelfPayConfirmed = true;
        InsuranceCoverageAmount = money(BigDecimal.ZERO);
        AdditionalSurcharge = money(BigDecimal.ZERO);
        PatientPayableAmount = EstimatedCost;
    }
    public void approveCost() { CostApprovalState = CostApprovalStatus.APPROVED; }
    public void rejectCost() { CostApprovalState = CostApprovalStatus.REJECTED; }
    public void resetApproval() { CostApprovalState = CostApprovalStatus.PENDING; }
    public void invalidateEstimate() {
    if (AmountPaid.signum() > 0) {
        throw new IllegalStateException(
            "An estimate cannot be invalidated after a payment has been recorded."
        );
    }

    EstimateAvailable = false;
    CostApprovalState = CostApprovalStatus.PENDING;
    InsuranceApprovalState = InsuranceApprovalStatus.NOT_REQUIRED;
    SelectedInsurancePolicy = null;
    InsuranceCoverageAmount = money(BigDecimal.ZERO);
    AdditionalSurcharge = money(BigDecimal.ZERO);
    PatientPayableAmount = money(BigDecimal.ZERO);
    SelfPayConfirmed = false;
}
    public void recordPayment(BigDecimal Amount) {
        requireNonNegative(Amount, "Payment amount");
        if (Amount.signum() == 0) throw new IllegalArgumentException("Payment amount must be greater than zero.");
        if (CostApprovalState != CostApprovalStatus.APPROVED) throw new IllegalStateException("Cost must be approved before payment.");
        if (AmountPaid.add(Amount).compareTo(PatientPayableAmount) > 0) throw new IllegalArgumentException("Payment exceeds the patient-payable amount.");
        AmountPaid = money(AmountPaid.add(Amount));
        PaymentStatus = AmountPaid.compareTo(PatientPayableAmount) >= 0 ? "Paid" : "Partially Paid";
    }
    public void calculateRestartFee(BigDecimal Fee) {
        requireNonNegative(Fee, "Restart fee");
        RestartFee = money(Fee);
        EstimatedCost = money(EstimatedCost.add(Fee));
        PatientPayableAmount = EstimatedCost;
        InsuranceCoverageAmount = money(BigDecimal.ZERO);
        AdditionalSurcharge = money(BigDecimal.ZERO);
        InsuranceApprovalState = InsuranceApprovalStatus.NOT_REQUIRED;
        SelfPayConfirmed = true;
        CostApprovalState = CostApprovalStatus.PENDING;
        AmountPaid = money(BigDecimal.ZERO);
        PaymentStatus = "Unpaid";
        EstimateAvailable = true;
        FinalCostRecorded = false;
        SelectedInsurancePolicy = null;
    }
    public void recordFinalCost(BigDecimal Value) {
        requireNonNegative(Value, "Final cost");
        FinalCost = money(Value);
        FinalCostRecorded = true;
    }
    private static BigDecimal money(BigDecimal Value) { return Value.setScale(2, RoundingMode.HALF_UP); }
    private static void requireNonNegative(BigDecimal Value, String Label) {
        if (Value == null || Value.signum() < 0) throw new IllegalArgumentException(Label + " cannot be negative or null.");
    }
}
