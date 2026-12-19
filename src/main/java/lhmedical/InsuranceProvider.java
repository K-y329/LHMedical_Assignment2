package lhmedical;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InsuranceProvider {
    private final int ProviderId;
    private String ProviderName;
    private String ContactNumber;
    private String Email;
    private final List<InsurancePolicy> Policies = new ArrayList<>();

    public InsuranceProvider(int ProviderId, String ProviderName, String ContactNumber, String Email) {
        if (ProviderId <= 0) throw new IllegalArgumentException("Provider ID must be positive.");
        this.ProviderId = ProviderId;
        if (ProviderName == null || ProviderName.isBlank()) throw new IllegalArgumentException("Provider name is required.");
        this.ProviderName = ProviderName.trim();
        this.ContactNumber = ContactNumber == null ? "" : ContactNumber.trim();
        this.Email = Email == null ? "" : Email.trim();
    }
    public int getProviderID() { return ProviderId; }
    public String getProviderName() { return ProviderName; }
    public String getContactNumber() { return ContactNumber; }
    public String getEmail() { return Email; }
    public List<InsurancePolicy> getPolicies() { return Collections.unmodifiableList(Policies); }
    public void addPolicy(InsurancePolicy InsurancePolicyRecord) {
        if (InsurancePolicyRecord == null) throw new IllegalArgumentException("Policy cannot be null.");
        if (!Policies.contains(InsurancePolicyRecord)) Policies.add(InsurancePolicyRecord);
    }
    public InsuranceApprovalStatus reviewInsuranceRequest(boolean Approved) {
        return Approved ? InsuranceApprovalStatus.APPROVED : InsuranceApprovalStatus.DENIED;
    }
    public InsuranceApprovalStatus returnInsuranceDecision(boolean Approved) {
        return reviewInsuranceRequest(Approved);
    }
}
