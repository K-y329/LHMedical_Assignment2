package lhmedical;

public class TreatmentPlan {
    private final int PlanId;
    private String TreatmentDescription;
    private int EstimatedDuration;
    private String PlanStatus;

    public TreatmentPlan(int PlanId, String TreatmentDescription, int EstimatedDuration) {
        if (PlanId <= 0) throw new IllegalArgumentException("Plan ID must be positive.");
        this.PlanId = PlanId;
        if (TreatmentDescription == null || TreatmentDescription.isBlank()) throw new IllegalArgumentException("Treatment description is required.");
        if (EstimatedDuration <= 0) throw new IllegalArgumentException("Treatment duration must be greater than zero days.");
        this.TreatmentDescription = TreatmentDescription.trim();
        this.EstimatedDuration = EstimatedDuration;
        this.PlanStatus = "Pending";
    }
    public int getPlanID() { return PlanId; }
    public String getTreatmentDescription() { return TreatmentDescription; }
    public int getEstimatedDuration() { return EstimatedDuration; }
    public String getPlanStatus() { return PlanStatus; }
    public void updatePlan(String Description, int Duration) {
        if (Description == null || Description.isBlank()) throw new IllegalArgumentException("Treatment description is required.");
        changeDuration(Duration);
        TreatmentDescription = Description.trim();
    }
    public void changeDuration(int Duration) {
        if (Duration <= 0) throw new IllegalArgumentException("Treatment duration must be greater than zero days.");
        EstimatedDuration = Duration;
    }
    public void approvePlan() { PlanStatus = "Approved"; }
    public void resetApproval() { PlanStatus = "Pending"; }
}
