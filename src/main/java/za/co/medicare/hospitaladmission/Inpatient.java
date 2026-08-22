package za.co.medicare.hospitaladmission;

public class Inpatient extends Patient {
    private final String wardNumber;
    private String bedNumber;

    public Inpatient(String patientId, String firstName, String lastName, int age,
                     String gender, String medicalCondition, String wardNumber) {
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
    }

    public String getWardNumber() { return wardNumber; }
    public String getBedNumber() { return bedNumber; }
    void setBedNumber(String bedNumber) { this.bedNumber = bedNumber; }

    @Override
    public String displayDetails() {
        return super.displayDetails() + String.format(" | Ward: %s | Bed: %s", wardNumber,
                bedNumber == null ? "Not allocated" : bedNumber);
    }
}
