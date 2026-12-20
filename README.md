# **LH Medical Treatment Management System - NetBeans Project**

This is the Java source project for Software Engineering Assignment 2. It implements the selected **Manage Patient Treatment Course** use case from Assignment 1.

The project is intended to be opened, built, run and tested **inside Apache NetBeans IDE**. It is supplied as source code.

## Environment

- IDE: Apache NetBeans with Maven project support
- JDK: Java 17 or later
- Build system: Apache Maven
- Test framework: JUnit 4.13.2
- User interface: Console demonstration; a GUI is not required by the assignment brief

## Open the project in NetBeans

1. Extract the NetBeans project ZIP to a normal folder.
2. Open Apache NetBeans.
3. Choose **File \> Open Project**.
4. Select the extracted `LHMedical_Assignment2` folder. It contains the Maven `pom.xml` file.
5. If prompted, select a JDK 17 or later Java platform.
6. Allow Maven to resolve the project plugins and JUnit 4.13.2 dependency. The first build requires an internet connection if the dependencies are not already cached.

## Run the application

1. Select the project in the NetBeans Projects window.
2. Choose **Run \> Run Project** or press **F6**.
3. The configured main class is `lhmedical.DemoApplication`.
4. The example patient/treatment workflow appears in the NetBeans Output window. The patient shown (Amina Khan) is fictional demonstration seed data written directly in `DemoApplication.java`; the demonstration does not prompt for patient data.

The demonstration uses fictional seed data. It shows patient and medical-history retrieval, practitioner assignment, treatment planning, treatment service delivery, cost estimation, a simulated insurance decision, cost approval, payment, prescription creation, notification and course completion.

## Run the JUnit 4 tests

1. Select the project in the NetBeans Projects window.
2. Choose **Run \> Test Project** (or right-click the project and select **Test**).
3. To run only the test class, open `src/test/java/lhmedical/TreatmentManagementSystemTest.java`, right-click in the editor and choose **Test File**.
4. NetBeans/Maven runs the 42 JUnit 4 test methods and displays the result in the Test Results and Output windows.

The project is configured with JUnit 4.13.2 in `pom.xml`. Maven may need internet access the first time to download JUnit and the Maven plugins. The final 42-test JUnit 4 suite was run in NetBeans and the reported result was 42 tests, 0 failures, 0 errors and 0 skipped, with **BUILD SUCCESS**.

## Project structure

```
LHMedical_Assignment2/
|-- .gitignore
|-- pom.xml
|-- nbactions.xml
|-- README.md
|-- docs_OCL_Specification.md
|-- docs/
|   |-- Assignment1_Class_Diagram.png
|   |-- Assignment1_UseCase_Diagram.png
|   |-- Assignment1_Sequence_Part1.png
|   |-- Assignment1_Sequence_Part2.png
|-- src/
    |-- main/java/lhmedical/
    |   |-- Patient.java
    |   |-- Practitioner.java
    |   |-- TreatmentCourse.java
    |   |-- TreatmentPlan.java
    |   |-- MedicalHistory.java
    |   |-- TreatmentCost.java
    |   |-- TreatmentManagementSystem.java
    |   |-- InsuranceProvider.java
    |   |-- InsurancePolicy.java
    |   |-- Notification.java
    |   |-- Prescription.java
    |   |-- TreatmentConstraints.java
    |   |-- Bridge Pattern classes and enums
    |   |-- DemoApplication.java
    |-- test/java/lhmedical/
        |-- TreatmentManagementSystemTest.java
```

## Important scope and prototype limitations

- All demonstration and test data are fictional.
- Records are held in memory and are not saved to a production database.
- Insurance-provider responses are simulated; there is no live insurer or payment-gateway connection.
- The application has no GUI, authentication service, external hospital API, production security controls or clinical audit integration.

## Main supporting document

`docs_OCL_Specification.md` contains the business-rule catalogue, class invariants, operation preconditions and postconditions, navigation/multiplicity expressions, and the mapping between OCL requirements and Java enforcement.
