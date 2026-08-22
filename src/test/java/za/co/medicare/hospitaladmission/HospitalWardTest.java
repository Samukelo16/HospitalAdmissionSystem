package za.co.medicare.hospitaladmission;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HospitalWardTest {
    private HospitalWard ward;

    @BeforeEach void setUp() { ward = new HospitalWard(); }

    private Patient outpatient(String id) {
        return new Patient(id, "Ada", "Zulu", 28, "Female", "Check-up", PatientCategory.OUTPATIENT);
    }
    private Inpatient inpatient(String id) {
        return new Inpatient(id, "Sam", "Khumalo", 40, "Male", "Observation", "Ward 1");
    }

    @Test void registersAndFindsPatient() {
        ward.registerPatient(outpatient("P001"));
        assertEquals("P001", ward.findPatient("P001").orElseThrow().getPatientId());
    }
    @Test void preventsDuplicatePatientIds() {
        ward.registerPatient(outpatient("P001"));
        assertThrows(IllegalArgumentException.class, () -> ward.registerPatient(outpatient("P001")));
    }
    @Test void updatesPatientDetails() {
        ward.registerPatient(outpatient("P001"));
        ward.updatePatient("P001", "Grace", "Moyo", 30, "Female", "Review");
        assertEquals("Moyo", ward.findPatient("P001").orElseThrow().getLastName());
    }
    @Test void deletesPatient() {
        ward.registerPatient(outpatient("P001"));
        ward.deletePatient("P001");
        assertTrue(ward.findPatient("P001").isEmpty());
    }
    @Test void allocatesAndReleasesBed() {
        Inpatient patient = inpatient("P001"); ward.registerPatient(patient);
        ward.allocateBed("P001", "B01");
        assertEquals("B01", patient.getBedNumber());
        ward.releaseBed("P001");
        assertNull(patient.getBedNumber());
    }
    @Test void preventsOccupiedBedAllocation() {
        ward.registerPatient(inpatient("P001")); ward.registerPatient(inpatient("P002"));
        ward.allocateBed("P001", "B01");
        assertThrows(IllegalStateException.class, () -> ward.allocateBed("P002", "B01"));
    }
    @Test void preventsAllocationWhenAllBedsOccupied() {
        for (int i = 1; i <= HospitalWard.BED_COUNT; i++) {
            String id = "P" + i; ward.registerPatient(inpatient(id)); ward.allocateBed(id, String.format("B%02d", i));
        }
        ward.registerPatient(inpatient("P21"));
        assertThrows(IllegalStateException.class, () -> ward.allocateBed("P21", "B01"));
        assertEquals(100.0, ward.getOccupancyPercentage());
    }
    @Test void sortsPatientsBySurnameThenId() {
        ward.registerPatient(new Patient("P002", "B", "Zulu", 20, "M", "X", PatientCategory.EMERGENCY));
        ward.registerPatient(new Patient("P001", "A", "Adam", 20, "F", "X", PatientCategory.OUTPATIENT));
        assertEquals("P001", ward.getPatientsSortedBySurname().get(0).getPatientId());
    }
}
