# LH Medical Treatment Management System - OCL Specification

- Selected use case: Manage Patient Treatment Course
- Model baseline: Assignment 1 class diagram and sequence diagrams
- Implementation: Java 17, NetBeans Maven project

## 1. OCL conventions and model alignment

OCL allows additional constraints to be specified for a UML model. An invariant specifies a condition which will always hold for every instance of a class. Pre-conditions specify conditions which must be met prior to invoking an operation and post-conditions specify conditions which are assured following invocation of an operation. @pre indicates values prior to the operation and result indicates the returned value of an operation.

OCL does not make any changes to models and does not assign values. Instead, Java classes and methods check and maintain the model constraints during execution.

Expressions refer to both classes and associations defined within the Assignment 1 model. UML attributes are used as specified (for example PatientID, DOB, CourseID, EstimatedCost, AppliedInsuranceSurcharge and IsRepeat). Association roles are specified in lowerCamelCase (for example patient, assignedPractitioners, treatmentPlan, treatmentCost and patientRecipient). Java fields employ PascalCase and use ‘Id’ to denote identifiers (for example PatientId and CourseId). OCL continues to use the original UML attribute names, PatientID and CourseID. Where UML attribute names in Assignment 1 differ from corresponding Java fields, OCL continues to use the UML attribute names. Details of how these map to Java are given below. The UML attribute Patient.DOB maps to the Java field Patient.DateOfBirth.

In addition, two properties have different names in the Java version, TreatmentCost.AppliedInsuranceSurcharge (UML/OCL) maps to the Java field TreatmentCost.AdditionalSurcharge and Prescription.IsRepeat (UML/OCL) maps to Prescription.Repeatable (Java). Again OCL employs the UML names. InsurancePolicy.AdditionalSurcharge has the same name in both the UML and Java versions.

Both CourseStatus and PrescriptionStatus in the Assignment 1 model are expressed as strings. However, to avoid non-valid states, the Java version uses enum types to represent these. Similarly, the original UML CostApprovalStatus and InsuranceApprovalStatus enums are also expressed as Java enums. In OCL, enum values are specified as EnumerationName::LiteralName.

For operations relating to the Treatment Management System, a ‘treatmentCourses’ collection is used to identify all courses that have been registered within the system. This collection is maintained within a Java in-memory map using course IDs as keys. Equivalent approaches are taken for storing information regarding registered patients, practitioners, providers and insurance policies.

## 2. Assignment 2 implementation refinements

The OCL baseline is the Assignment 1 class model. The Java implementation introduces a small number of state attributes needed to distinguish workflow states that cannot be inferred safely from a numeric value alone. These refinements must be considered part of the Assignment 2 implementation model and should be shown if the class diagram is redrawn for the implementation.

| Class | Additional implementation attribute | Reason |
| --- | --- | --- |
| `TreatmentCost` | `EstimateAvailable : Boolean` | Distinguishes an estimate that has not yet been calculated or has been invalidated from an estimate whose numeric value is zero. |
| `TreatmentCost` | `SelfPayConfirmed : Boolean` | Records the patient's explicit decision after insurance denial. |
| `TreatmentCost` | `FinalCostRecorded : Boolean` | Distinguishes a recorded final cost of zero from a final cost that has not yet been entered. |
| `TreatmentCost` | `AmountPaid : Decimal` | Tracks accumulated payments so that the outstanding balance and overpayment rule can be checked. |
| `TreatmentCourse` | `TreatmentServices : Collection(TreatmentService)` | Retains selected services so their service and delivery charges can be included in the estimate. |

The Java implementation also uses `CourseStatus`, `NotificationStatus` and `PrescriptionStatus` enumerations internally, whereas the Assignment 1 diagram models some of these status properties as strings. The OCL examples therefore use the Assignment 1 status labels as strings for course, notification and prescription states, and use the two original UML enumerations for cost and insurance approval states.

## 3. Business rules catalogue

| ID | Business rule | Constraint category | Main Java enforcement |
| --- | --- | --- | --- |
| BR-01 | A patient and all practitioners used to create a course must already be registered. Identifiers must be unique. | Precondition / uniqueness | `registerPatient()`; `registerPractitioner()`; `startTreatmentCourse()` |
| BR-02 | Every treatment course belongs to exactly one patient; a patient may have zero or more courses. | Navigation / multiplicity | `Patient.addTreatmentCourse()`; `TreatmentCourse.patient` |
| BR-03 | Every treatment course has at least one assigned practitioner; a practitioner may be assigned to zero or more courses. | Multiplicity | `assignPractitioner()` |
| BR-04 | Each treatment course has one contact practitioner, and that practitioner must be among its assigned practitioners. | Invariant | `assignContactPractitioner()`; `TreatmentConstraints` |
| BR-05 | Every persisted treatment course has exactly one treatment plan and one treatment-cost record. | Multiplicity | `setTreatmentPlan()`; `setTreatmentCost()` |
| BR-06 | Estimated treatment duration must be greater than zero days. | Invariant / precondition | `TreatmentPlan` constructor; `changeDuration()` |
| BR-07 | Base costs, additional costs, fees, surcharges, coverage amounts, restart fees and payments must not be negative; a payment must be greater than zero. | Invariant / precondition | `TreatmentCost`; `InsurancePolicy`; `TreatmentConstraints` |
| BR-08 | An insurance policy selected for a course must belong to the same patient. An inactive or expired policy is not sent for approval; the system records a denial. | Navigation / conditional postcondition | `requestInsuranceApproval()`; `checkPolicyValidity()` |
| BR-09 | Insurance coverage cannot exceed the estimated course cost or the policy coverage limit. | Invariant | `calculateInsuranceCoverage()`; `TreatmentConstraints` |
| BR-10 | If insurance is denied, treatment cost cannot be approved until the patient explicitly accepts self-payment. If the patient declines, the course is not approved. | Precondition / postcondition | `handleInsuranceDenial()`; `approveTreatmentCost()` |
| BR-11 | A course becomes Ready only when a current estimate and treatment plan have both been approved. | State constraint | `approveTreatmentCost()`; `markReady()` |
| BR-12 | Payment can be recorded only after cost approval and cannot exceed the outstanding patient-payable amount. | Precondition / invariant | `recordPayment()` |
| BR-13 | A completed treatment course has a recorded final cost and actual completion date. | Invariant / postcondition | `completeTreatmentCourse()`; `completeCourse()` |
| BR-14 | Only a completed or cancelled course may be restarted, and a positive restart fee must be applied. | Precondition | `restartTreatmentCourse()` |
| BR-15 | Each notification is addressed to exactly one recipient: a patient or a practitioner, but not both. | XOR invariant / multiplicity | `Notification` constructor; `checkNotificationInvariant()` |
| BR-16 | Each prescription belongs to one treatment course and is issued by a practitioner assigned to that course. | Navigation / invariant | `Prescription` constructor; `checkPrescriptionInvariant()` |
| BR-17 | Only an active prescription marked as repeatable (`IsRepeat = true`) can generate a repeat prescription. | Precondition | `generateRepeatPrescription()` |
| BR-18 | Each treatment service has one delivery implementation. Service and delivery fees are included in the estimate. | Required implementation / calculation | `TreatmentService`; `IServiceImplementation`; `estimateTreatmentCost()` |
| BR-19 | Patient records require a positive ID, a non-empty name and contact number, and a defined date of birth. The Java implementation also rejects future dates of birth. | Invariant / input validation | `Patient` constructor; `updateDetails()`; patient validation methods |

## 4. Class invariants

### 4.1 Patient and Practitioner identifiers

```
context Patient
inv PositivePatientId:
    self.PatientID > 0

inv PatientNameProvided:
    not self.FullName.oclIsUndefined() and self.FullName.size() > 0

inv PatientDateOfBirthProvided:
    not self.DOB.oclIsUndefined()

inv PatientContactNumberProvided:
    not self.ContactNumber.oclIsUndefined() and self.ContactNumber.size() > 0

context Practitioner
inv PositivePractitionerId:
    self.PractitionerID > 0

-- Patient update operation contract
context Patient::updateDetails(FullName : String, DateOfBirth : Date, ContactNumber : String)
pre NameProvided:
    not FullName.oclIsUndefined() and FullName.size() > 0
pre DateOfBirthProvided:
    not DateOfBirth.oclIsUndefined()
pre ContactNumberProvided:
    not ContactNumber.oclIsUndefined() and ContactNumber.size() > 0
post NameUpdated:
    self.FullName = FullName
post DateOfBirthUpdated:
    self.DOB = DateOfBirth
post ContactNumberUpdated:
    self.ContactNumber = ContactNumber
```

The Java implementation also rejects a date of birth later than the current date. `updateDetails()` validates all supplied values before changing any field, so an invalid update does not partly change the patient record.

### 4.2 TreatmentCourse relationships and status

```
context TreatmentCourse
inv HasOnePatient:
    not self.patient.oclIsUndefined()

inv AtLeastOneAssignedPractitioner:
    self.assignedPractitioners->notEmpty()

inv HasOneContactPractitioner:
    not self.contactPractitioner.oclIsUndefined()

inv ContactPractitionerIsAssigned:
    self.assignedPractitioners->includes(self.contactPractitioner)

inv HasOneTreatmentPlan:
    not self.treatmentPlan.oclIsUndefined()

inv HasOneTreatmentCost:
    not self.treatmentCost.oclIsUndefined()

inv CompletedCourseHasEndDate:
    self.CourseStatus = 'Completed' implies
        not self.ActualEndDate.oclIsUndefined()

inv CompletedCourseHasFinalCost:
    self.CourseStatus = 'Completed' implies
        self.treatmentCost.FinalCostRecorded = true
```

### 4.3 Patient navigation and optional medical history

```
context Patient
inv OptionalMedicalHistoryBelongsToPatient:
    self.medicalHistory.oclIsUndefined() or
    self.medicalHistory.patient = self

inv AllCoursesReferBackToPatient:
    self.treatmentCourses->forAll(CourseItem : TreatmentCourse |
        CourseItem.patient = self)
```

### 4.4 TreatmentPlan and TreatmentCost

```
context TreatmentPlan
inv PositiveEstimatedDuration:
    self.EstimatedDuration > 0

context TreatmentCost
inv NonNegativeEstimatedCost:
    self.EstimatedCost >= 0

inv NonNegativeFinalCost:
    self.FinalCost >= 0

inv NonNegativeRestartFee:
    self.RestartFee >= 0

inv NonNegativePatientPayableAmount:
    self.PatientPayableAmount >= 0

inv NonNegativeInsuranceCoverage:
    self.InsuranceCoverageAmount >= 0

inv NonNegativeAppliedInsuranceSurcharge:
    self.AppliedInsuranceSurcharge >= 0

inv NonNegativeAmountPaid:
    self.AmountPaid >= 0

inv PaymentsDoNotExceedPatientPayableAmount:
    self.AmountPaid <= self.PatientPayableAmount

inv CoverageDoesNotExceedEstimate:
    self.InsuranceCoverageAmount <= self.EstimatedCost

inv CoverageDoesNotExceedPolicyLimit:
    self.insurancePolicy.oclIsUndefined() or
    self.InsuranceCoverageAmount <= self.insurancePolicy.CoverageLimit

inv ApprovedCostHasCurrentEstimate:
    self.CostApprovalStatus = CostApprovalStatus::Approved implies
    self.EstimateAvailable = true
```

### 4.5 InsurancePolicy

```
context InsurancePolicy
inv NonNegativeCoverageLimit:
    self.CoverageLimit >= 0

inv NonNegativePolicySurcharge:
    self.AdditionalSurcharge >= 0

inv PolicyHasPatientAndProvider:
    not self.patient.oclIsUndefined() and
    not self.provider.oclIsUndefined()
```

### 4.6 Notification and Prescription

```
context Notification
inv ExactlyOneRecipient:
    not self.patientRecipient.oclIsUndefined() xor
    not self.practitionerRecipient.oclIsUndefined()

context Prescription
inv HasTreatmentCourse:
    not self.treatmentCourse.oclIsUndefined()

inv HasIssuingPractitioner:
    not self.issuingPractitioner.oclIsUndefined()

inv IssuingPractitionerIsAssigned:
    self.treatmentCourse.assignedPractitioners->includes(
        self.issuingPractitioner)
```

### 4.7 Bridge Pattern implementation

```
context TreatmentService
inv HasDeliveryImplementation:
    not self.implementation.oclIsUndefined()

inv NonNegativeServiceFee:
    self.ServiceFee >= 0
```

The implementation interface is required by the abstraction. Both `InHouseService` and `ExternalHospitalService` provide the same `IServiceImplementation` contract. `MedicationService`, `ConsultationService`, `SurgicalTreatment` and `VaccinationService` are refined treatment-service abstractions.

## 5. Operation preconditions and postconditions

### 5.1 Registering a patient and practitioner

```
context TreatmentManagementSystem::registerPatient(PatientRecord : Patient)
pre PatientProvided:
    not PatientRecord.oclIsUndefined()
pre PatientIdIsUnique:
    self.patients->forAll(PatientItem : Patient |
        PatientItem.PatientID <> PatientRecord.PatientID)
post PatientRegistered:
    self.patients->includes(PatientRecord)

context TreatmentManagementSystem::registerPractitioner(PractitionerRecord : Practitioner)
pre PractitionerProvided:
    not PractitionerRecord.oclIsUndefined()
pre PractitionerIdIsUnique:
    self.practitioners->forAll(PractitionerItem : Practitioner |
        PractitionerItem.PractitionerID <> PractitionerRecord.PractitionerID)
post PractitionerRegistered:
    self.practitioners->includes(PractitionerRecord)
```

### 5.2 Creating a treatment course

```
context TreatmentManagementSystem::startTreatmentCourse(
    CourseId : Integer,
    PatientId : Integer,
    PractitionerIDs : Sequence(Integer),
    ContactPractitionerId : Integer,
    CoursePlan : TreatmentPlan,
    CourseCost : TreatmentCost) : TreatmentCourse
pre CourseIdIsUnique:
    self.treatmentCourses->forAll(CourseItem : TreatmentCourse |
        CourseItem.CourseID <> CourseId)
pre PatientIsRegistered:
    self.patients->exists(PatientItem : Patient |
        PatientItem.PatientID = PatientId)
pre AtLeastOnePractitionerId:
    not PractitionerIDs->isEmpty()
pre AllPractitionersAreRegistered:
    PractitionerIDs->forAll(PractitionerId : Integer |
        self.practitioners->exists(PractitionerItem : Practitioner |
            PractitionerItem.PractitionerID = PractitionerId))
pre ContactPractitionerIsIncluded:
    PractitionerIDs->includes(ContactPractitionerId)
pre PlanAndCostAreProvided:
    not CoursePlan.oclIsUndefined() and
    not CourseCost.oclIsUndefined()
post CourseIsReturned:
    not result.oclIsUndefined()
post CourseHasPatient:
    result.patient.PatientID = PatientId
post CourseHasPractitioners:
    result.assignedPractitioners->size() = PractitionerIDs->asSet()->size()
post EveryRequestedPractitionerIsAssigned:
    PractitionerIDs->asSet()->forAll(PractitionerId : Integer |
        result.assignedPractitioners->exists(AssignedPractitioner : Practitioner |
            AssignedPractitioner.PractitionerID = PractitionerId))
post ContactPractitionerIsAssigned:
    result.assignedPractitioners->includes(result.contactPractitioner)
post CorrectContactPractitionerSelected:
    result.contactPractitioner.PractitionerID = ContactPractitionerId
post CourseHasPlanAndCost:
    result.treatmentPlan = CoursePlan and
    result.treatmentCost = CourseCost
post CourseIsRegistered:
    self.treatmentCourses->includes(result)
```

### 5.3 Assigning an additional practitioner

```
context TreatmentCourse::assignPractitioner(AssignedPractitioner : Practitioner)
pre PractitionerProvided:
    not AssignedPractitioner.oclIsUndefined()
pre PractitionerNotAlreadyAssigned:
    not self.assignedPractitioners->includes(AssignedPractitioner)
post PractitionerAssigned:
    self.assignedPractitioners =
        self.assignedPractitioners@pre->including(AssignedPractitioner)
```

### 5.4 Calculating an estimated treatment cost

```
context TreatmentCost::calculateEstimatedCost(
    BaseCost : Real,
    AdditionalCosts : Real)
pre NonNegativeBaseCost:
    BaseCost >= 0
pre NonNegativeAdditionalCosts:
    AdditionalCosts >= 0
pre NoPaymentsRecorded:
    self.AmountPaid = 0
post EstimateRecorded:
    self.EstimatedCost = BaseCost + AdditionalCosts
post EstimateMarkedAvailable:
    self.EstimateAvailable = true
post PatientPayableInitiallyEqualsEstimate:
    self.PatientPayableAmount = self.EstimatedCost
post CostDecisionReset:
    self.CostApprovalStatus = CostApprovalStatus::Pending
post InsuranceDecisionReset:
    self.InsuranceApprovalStatus = InsuranceApprovalStatus::NotRequired
post SelfPaymentDecisionReset:
    self.SelfPayConfirmed = false
```

The Java method adds any service and delivery charges to `AdditionalCosts` before calling this operation.

### 5.5 Requesting insurance approval

```
context TreatmentManagementSystem::requestInsuranceApproval(
    CourseId : Integer,
    PolicyId : Integer) : Boolean
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre PolicyExists:
    self.insurancePolicies->exists(PolicyItem : InsurancePolicy |
        PolicyItem.PolicyID = PolicyId)
pre CurrentEstimateExists:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
        CourseRecord.treatmentCost.EstimateAvailable = true
pre CostApprovalIsPending:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.CostApprovalStatus =
        CostApprovalStatus::Pending
pre PolicyBelongsToCoursePatient:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
    let PolicyRecord = self.insurancePolicies->any(PolicyItem : InsurancePolicy |
        PolicyItem.PolicyID = PolicyId) in
        PolicyRecord.patient = CourseRecord.patient
post PolicySelectedForCourse:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
    let PolicyRecord = self.insurancePolicies->any(PolicyItem : InsurancePolicy |
        PolicyItem.PolicyID = PolicyId) in
        CourseRecord.treatmentCost.insurancePolicy = PolicyRecord
post DecisionStateRecorded:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
    let PolicyRecord = self.insurancePolicies->any(PolicyItem : InsurancePolicy |
        PolicyItem.PolicyID = PolicyId) in
        if PolicyRecord.checkPolicyValidity() then
            result = true and
            CourseRecord.treatmentCost.InsuranceApprovalStatus = InsuranceApprovalStatus::Pending
        else
            result = false and
            CourseRecord.treatmentCost.InsuranceApprovalStatus = InsuranceApprovalStatus::Denied
        endif
```

### 5.6 Processing the insurance provider's decision

```
context TreatmentManagementSystem::processInsuranceDecision(
    CourseId : Integer,
    Decision : InsuranceApprovalStatus)
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre InsuranceDecisionIsPending:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.InsuranceApprovalStatus =
        InsuranceApprovalStatus::Pending
pre SelectedPolicyExists:
    not self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.insurancePolicy.oclIsUndefined()
pre ApprovedPolicyIsValid:
    Decision = InsuranceApprovalStatus::Approved implies
        self.treatmentCourses->any(CourseItem : TreatmentCourse |
            CourseItem.CourseID = CourseId).treatmentCost.insurancePolicy.checkPolicyValidity()
pre DecisionIsFinal:
    Decision = InsuranceApprovalStatus::Approved or
    Decision = InsuranceApprovalStatus::Denied
post DecisionRecorded:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.InsuranceApprovalStatus = Decision
```

### 5.7 Handling an insurance denial

```
context TreatmentManagementSystem::handleInsuranceDenial(
    CourseId : Integer,
    AcceptsSelfPayment : Boolean)
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre InsuranceWasDenied:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.InsuranceApprovalStatus =
        InsuranceApprovalStatus::Denied
post PatientDecisionApplied:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
        if AcceptsSelfPayment then
            CourseRecord.treatmentCost.SelfPayConfirmed = true and
            CourseRecord.treatmentCost.InsuranceCoverageAmount = 0 and
            CourseRecord.treatmentCost.AppliedInsuranceSurcharge = 0 and
            CourseRecord.treatmentCost.PatientPayableAmount =
                CourseRecord.treatmentCost.EstimatedCost
        else
            CourseRecord.CourseStatus = 'Not Approved'
        endif
```

### 5.8 Approving or rejecting treatment cost

```
context TreatmentManagementSystem::approveTreatmentCost(CourseId : Integer)
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre CurrentEstimateExists:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.EstimateAvailable = true
pre CostDecisionIsPending:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.CostApprovalStatus =
        CostApprovalStatus::Pending
pre InsuranceDecisionIsComplete:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.InsuranceApprovalStatus <>
        InsuranceApprovalStatus::Pending
pre SelfPaymentAcceptedAfterDenial:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
        CourseRecord.treatmentCost.InsuranceApprovalStatus = InsuranceApprovalStatus::Denied
        implies CourseRecord.treatmentCost.SelfPayConfirmed = true
post CostApproved:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.CostApprovalStatus =
        CostApprovalStatus::Approved
post PlanAndCourseApproved:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
        CourseRecord.treatmentPlan.PlanStatus = 'Approved' and
        CourseRecord.CourseStatus = 'Ready'

context TreatmentManagementSystem::rejectTreatmentCost(CourseId : Integer)
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre CurrentEstimateExists:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.EstimateAvailable = true
pre CostDecisionIsPending:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.CostApprovalStatus =
        CostApprovalStatus::Pending
pre InsuranceDecisionIsComplete:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.InsuranceApprovalStatus <>
        InsuranceApprovalStatus::Pending
post CostRejected:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
        CourseRecord.treatmentCost.CostApprovalStatus = CostApprovalStatus::Rejected and
        CourseRecord.CourseStatus = 'Not Approved'
```

### 5.9 Recording a payment

```
context TreatmentCost::recordPayment(Amount : Real)
pre PositivePayment:
    Amount > 0
pre CostAlreadyApproved:
    self.CostApprovalStatus = CostApprovalStatus::Approved
pre PaymentWithinOutstandingBalance:
    self.AmountPaid + Amount <= self.PatientPayableAmount
post AmountPaidIncreased:
    self.AmountPaid = self.AmountPaid@pre + Amount
post PaymentStatusUpdated:
    if self.AmountPaid >= self.PatientPayableAmount then
        self.PaymentStatus = 'Paid'
    else
        self.PaymentStatus = 'Partially Paid'
    endif
```

### 5.10 Editing a treatment course

```
context TreatmentCourse::updatePlan(Description : String, DurationDays : Integer)
pre CourseCanBeEdited:
    self.CourseStatus <> 'Completed' and self.CourseStatus <> 'Cancelled'
pre NoPaymentsRecorded:
    self.treatmentCost.AmountPaid = 0
pre DescriptionProvided:
    not Description.oclIsUndefined() and Description.size() > 0
pre PositiveDuration:
    DurationDays > 0
post DescriptionUpdated:
    self.treatmentPlan.TreatmentDescription = Description
post DurationUpdated:
    self.treatmentPlan.EstimatedDuration = DurationDays
post EstimateInvalidated:
    self.treatmentCost.EstimateAvailable = false
post CostApprovalReset:
    self.treatmentCost.CostApprovalStatus = CostApprovalStatus::Pending
post InsuranceDecisionReset:
    self.treatmentCost.InsuranceApprovalStatus = InsuranceApprovalStatus::NotRequired
post SelfPaymentDecisionReset:
    self.treatmentCost.SelfPayConfirmed = false
post CourseReturnsToPlanning:
    self.CourseStatus = 'Planning'
```

### 5.11 Starting treatment

```
context TreatmentManagementSystem::startTreatment(CourseId : Integer)
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre CourseIsReady:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).CourseStatus = 'Ready'
post CourseInProgress:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).CourseStatus = 'In Progress'
```

### 5.12 Completing treatment

```
context TreatmentManagementSystem::completeTreatmentCourse(
    CourseId : Integer,
    FinalCost : Real)
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre CourseCanBeCompleted:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
        CourseRecord.CourseStatus = 'Ready' or
        CourseRecord.CourseStatus = 'In Progress'
pre FinalCostIsNonNegative:
    FinalCost >= 0
post FinalCostRecorded:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.FinalCost = FinalCost
post FinalCostRecordedFlagSet:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.FinalCostRecorded = true
post CourseCompleted:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).CourseStatus = 'Completed'
post ActualEndDateRecorded:
    not self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).ActualEndDate.oclIsUndefined()
```

### 5.13 Restarting treatment

```
context TreatmentManagementSystem::restartTreatmentCourse(
    CourseId : Integer,
    RestartFee : Real)
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre CourseCanBeRestarted:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
        CourseRecord.CourseStatus = 'Completed' or
        CourseRecord.CourseStatus = 'Cancelled'
pre PositiveRestartFee:
    RestartFee > 0
post RestartFeeRecorded:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.RestartFee = RestartFee
post EstimateIncludesRestartFee:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentCost.EstimatedCost =
        self.treatmentCourses->any(CourseItem : TreatmentCourse |
            CourseItem.CourseID = CourseId).treatmentCost.EstimatedCost@pre + RestartFee
post CourseReturnsToPlanning:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).CourseStatus = 'Planning'
```

### 5.14 Sending a notification

```
context TreatmentManagementSystem::sendNotification(
    CourseId : Integer,
    Message : String,
    PatientRecipient : Patient,
    PractitionerRecipient : Practitioner) : Notification
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre ExactlyOneRecipient:
    (not PatientRecipient.oclIsUndefined()) xor
    (not PractitionerRecipient.oclIsUndefined())
pre MessageProvided:
    not Message.oclIsUndefined() and Message.size() > 0
post NotificationCreated:
    result.message = Message
post RecipientAssigned:
    result.patientRecipient = PatientRecipient and
    result.practitionerRecipient = PractitionerRecipient
post NotificationSent:
    result.NotificationStatus = 'Sent'
post NotificationLinkedToCourse:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).notifications->includes(result)
```

### 5.15 Creating and repeating prescriptions

```
context TreatmentManagementSystem::createPrescription(
    CourseId : Integer,
    PractitionerId : Integer,
    MedicationDetails : String,
    Repeatable : Boolean) : Prescription
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre PractitionerExists:
    self.practitioners->exists(PractitionerItem : Practitioner |
        PractitionerItem.PractitionerID = PractitionerId)
pre PractitionerAssignedToCourse:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
    let PractitionerRecord = self.practitioners->any(PractitionerItem : Practitioner |
        PractitionerItem.PractitionerID = PractitionerId) in
        CourseRecord.assignedPractitioners->includes(PractitionerRecord)
pre MedicationDetailsProvided:
    not MedicationDetails.oclIsUndefined() and MedicationDetails.size() > 0
post PrescriptionCreated:
    result.treatmentCourse.CourseID = CourseId and
    result.issuingPractitioner.PractitionerID = PractitionerId and
    result.MedicationDetails = MedicationDetails and
    result.IsRepeat = Repeatable

context TreatmentManagementSystem::generateRepeatPrescription(
    CourseId : Integer,
    OriginalPrescriptionId : Integer) : Prescription
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre OriginalPrescriptionExists:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).prescriptions->exists(PrescriptionItem : Prescription |
            PrescriptionItem.PrescriptionID = OriginalPrescriptionId)
pre OriginalPrescriptionIsRepeatableAndActive:
    let OriginalRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).prescriptions->any(PrescriptionItem : Prescription |
            PrescriptionItem.PrescriptionID = OriginalPrescriptionId) in
        OriginalRecord.IsRepeat = true and
        OriginalRecord.PrescriptionStatus = 'Active'
post RepeatCreated:
    result.treatmentCourse.CourseID = CourseId
post MedicationDetailsPreserved:
    result.MedicationDetails = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).prescriptions->any(PrescriptionItem : Prescription |
            PrescriptionItem.PrescriptionID = OriginalPrescriptionId).MedicationDetails
```

### 5.16 Delivering a treatment service

```
context TreatmentManagementSystem::provideTreatmentService(
    CourseId : Integer,
    TreatmentServiceRecord : TreatmentService) : String
pre CourseExists:
    self.treatmentCourses->exists(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId)
pre ServiceProvided:
    not TreatmentServiceRecord.oclIsUndefined()
pre ServiceHasImplementation:
    not TreatmentServiceRecord.implementation.oclIsUndefined()
pre CourseCanReceiveService:
    let CourseRecord = self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId) in
        CourseRecord.CourseStatus <> 'Cancelled' and
        CourseRecord.CourseStatus <> 'Not Approved'
post ServiceAssociatedWithCourse:
    self.treatmentCourses->any(CourseItem : TreatmentCourse |
        CourseItem.CourseID = CourseId).treatmentServices->includes(TreatmentServiceRecord)
post ServiceChargeIsNonNegative:
    TreatmentServiceRecord.getTotalServiceCharge() >= 0
```

## 6. Navigation and multiplicities

| Association from Assignment 1 | Multiplicity | Navigation or OCL expression |
| --- | --- | --- |
| Patient - TreatmentCourse | Patient `1`; courses `0..*` | `self.treatmentCourses->forAll(CourseItem : TreatmentCourse \| CourseItem.patient = self)` |
| Practitioner - assigned TreatmentCourse | Practitioner `0..*`; each course `1..*` practitioners | `self.assignedPractitioners->notEmpty()` |
| Contact Practitioner - TreatmentCourse | Practitioner `0..*`; each course exactly `1` contact | `self.assignedPractitioners->includes(self.contactPractitioner)` |
| TreatmentCourse - TreatmentPlan | `1 : 1` | `not self.treatmentPlan.oclIsUndefined()` |
| Patient - MedicalHistory | Patient `0..1` history; each history `1` patient | `self.medicalHistory.oclIsUndefined() or self.medicalHistory.patient = self` |
| TreatmentCourse - TreatmentCost | `1 : 1` | `not self.treatmentCost.oclIsUndefined()` |
| InsuranceProvider - InsurancePolicy | Provider `0..*`; each policy `1` provider | `self.policies->forAll(PolicyItem : InsurancePolicy \| PolicyItem.provider = self)` |
| Patient - InsurancePolicy | Patient `0..*`; each policy `1` patient | `self.insurancePolicies->forAll(PolicyItem : InsurancePolicy \| PolicyItem.patient = self)` |
| InsurancePolicy - TreatmentCost | Policy `0..*`; each cost `0..1` policy | `self.treatmentCost.insurancePolicy.oclIsUndefined() or self.treatmentCost.insurancePolicy.patient = self.patient` (from a TreatmentCourse context) |
| TreatmentCourse - Notification | Course `1`; notifications `0..*` | `self.notifications` (from a TreatmentCourse context) |
| Notification - recipient | Exactly one Patient OR Practitioner | `not self.patientRecipient.oclIsUndefined() xor not self.practitionerRecipient.oclIsUndefined()` |
| TreatmentCourse - Prescription | Course `1`; prescriptions `0..*` | `self.prescriptions->forAll(PrescriptionItem : Prescription \| PrescriptionItem.treatmentCourse = self)` |
| Practitioner - Prescription | Practitioner `1`; issued prescriptions `0..*` | `self.issuedPrescriptions->forAll(PrescriptionItem : Prescription \| PrescriptionItem.issuingPractitioner = self)` |

The InsurancePolicy-TreatmentCost navigation expression is evaluated from a TreatmentCourse context because the Java `TreatmentCost` class does not store a reverse reference to its `TreatmentCourse`. The notification collection is also navigated from `TreatmentCourse` using `self.notifications`; the Java `Notification` class does not store a reverse reference to its course. In OCL, navigation through a single-valued association uses dot notation (for example, `CourseRecord.patient`). Navigation to multiple related objects returns a collection and collection operations use the arrow notation (`->`), such as `->size()`, `->notEmpty()`, `->includes()`, `->forAll()` and `->exists()`.

## 7. OCL-to-Java implementation mapping

| OCL rule or contract | Java enforcement |
| --- | --- |
| Patient/practitioner existence and unique IDs | `TreatmentManagementSystem.registerPatient`, `registerPractitioner`, `startTreatmentCourse` |
| Assigned-practitioner and contact-practitioner constraints | `TreatmentCourse.assignPractitioner`, `assignContactPractitioner`, `TreatmentConstraints.checkTreatmentCourseInvariant` |
| One plan and one cost record | `TreatmentCourse.setTreatmentPlan`, `setTreatmentCost` |
| Positive treatment duration | `TreatmentPlan` constructor, `updatePlan`, `changeDuration` |
| Non-negative financial values | `TreatmentCost.requireNonNegative`; Java field `AdditionalSurcharge` (UML `AppliedInsuranceSurcharge`); `InsurancePolicy` constructor |
| Current estimate and patient-owned insurance policy | `TreatmentManagementSystem.requestInsuranceApproval` |
| Insurance decision is pending before processing | `TreatmentManagementSystem.processInsuranceDecision` |
| Self-payment decision after denial | `TreatmentManagementSystem.handleInsuranceDenial`, `approveTreatmentCost` |
| Approved estimate before Ready state | `TreatmentManagementSystem.approveTreatmentCost`, `TreatmentCourse.markReady` |
| Payment amount and approval | `TreatmentCost.recordPayment` |
| Completed course has final cost and date | `TreatmentManagementSystem.completeTreatmentCourse`, `TreatmentCourse.completeCourse`, `TreatmentConstraints` |
| Positive restart fee | `TreatmentManagementSystem.restartTreatmentCourse`, `TreatmentCost.calculateRestartFee` |
| XOR notification recipient | `Notification` constructor, `TreatmentConstraints.checkNotificationInvariant` |
| Prescription assignment and repeat conditions | `Prescription` constructor; Java field `Repeatable` (UML `IsRepeat`); `generateRepeatPrescription` |
| Service implementation and fee calculation | `TreatmentService`, `IServiceImplementation`, `TreatmentManagementSystem.estimateTreatmentCost` |
| Patient identity and contact validation | `Patient` constructor, `validateFullName()`, `validateDateOfBirth()`, `validateContactNumber()`, `updateDetails()` |

OCL defines the intended conditions, Java enforces them, and JUnit tests in `TreatmentManagementSystemTest` check both valid and invalid cases.
