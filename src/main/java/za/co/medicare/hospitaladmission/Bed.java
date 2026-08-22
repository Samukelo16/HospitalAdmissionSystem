package za.co.medicare.hospitaladmission;


public class Bed {
    private final String bedNumber;
    private Inpatient patient;

    public Bed(String bedNumber) { this.bedNumber = bedNumber; }
    public String getBedNumber() { return bedNumber; }
    public Inpatient getPatient() { return patient; }
    public boolean isOccupied() { return patient != null; }
    void assign(Inpatient patient) { this.patient = patient; }
    void release() { this.patient = null; }
}
