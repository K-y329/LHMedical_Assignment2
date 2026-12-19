package lhmedical;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InsurancePolicy {
    private final int PolicyId;
    private final String PolicyNumber;
    private final BigDecimal CoverageLimit;
    private final LocalDate ExpiryDate;
    private String PolicyStatus;
    private final BigDecimal AdditionalSurcharge;
    private final Patient PatientRecord;
    private final InsuranceProvider InsuranceProviderRecord;

    public InsurancePolicy(int PolicyId, String PolicyNumber, BigDecimal CoverageLimit,
                            LocalDate ExpiryDate, String PolicyStatus, BigDecimal AdditionalSurcharge,
                            Patient PatientRecord, InsuranceProvider InsuranceProviderRecord) {
        if (PolicyId <= 0) throw new IllegalArgumentException("Policy ID must be positive.");
        if (PolicyNumber == null || PolicyNumber.isBlank()) throw new IllegalArgumentException("Policy number is required.");
        if (CoverageLimit == null || CoverageLimit.signum() < 0) throw new IllegalArgumentException("Coverage limit cannot be negative.");
        if (ExpiryDate == null) throw new IllegalArgumentException("Policy expiry date is required.");
        if (AdditionalSurcharge == null || AdditionalSurcharge.signum() < 0) throw new IllegalArgumentException("Surcharge cannot be negative.");
        if (PatientRecord == null || InsuranceProviderRecord == null) throw new IllegalArgumentException("Policy must have a patient and provider.");
        this.PolicyId = PolicyId;
        this.PolicyNumber = PolicyNumber.trim();
        this.CoverageLimit = CoverageLimit;
        this.ExpiryDate = ExpiryDate;
        this.PolicyStatus = PolicyStatus == null ? "Active" : PolicyStatus.trim();
        this.AdditionalSurcharge = AdditionalSurcharge;
        this.PatientRecord = PatientRecord;
        this.InsuranceProviderRecord = InsuranceProviderRecord;
    }
    public int getPolicyID() { return PolicyId; }
    public String getPolicyNumber() { return PolicyNumber; }
    public BigDecimal getCoverageLimit() { return CoverageLimit; }
    public LocalDate getExpiryDate() { return ExpiryDate; }
    public String getPolicyStatus() { return PolicyStatus; }
    public BigDecimal getAdditionalSurcharge() { return AdditionalSurcharge; }
    public Patient getPatient() { return PatientRecord; }
    public InsuranceProvider getProvider() { return InsuranceProviderRecord; }
    public boolean checkPolicyValidity() {
        return "active".equalsIgnoreCase(PolicyStatus) && !ExpiryDate.isBefore(LocalDate.now());
    }
    public void deactivate() { PolicyStatus = "Inactive"; }
}
