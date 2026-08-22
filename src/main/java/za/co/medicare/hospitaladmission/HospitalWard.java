package za.co.medicare.hospitaladmission;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class HospitalWard {
    public static final int BED_COUNT = 20;
    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final Map<String, Bed> beds = new LinkedHashMap<>();

    public HospitalWard() {
        for (int number = 1; number <= BED_COUNT; number++) {
            String bedNumber = String.format("B%02d", number);
            beds.put(bedNumber, new Bed(bedNumber));
        }
    }

    public void registerPatient(Patient patient) {
        if (patients.containsKey(patient.getPatientId())) {
            throw new IllegalArgumentException("A patient with ID " + patient.getPatientId() + " already exists.");
        }
        patients.put(patient.getPatientId(), patient);
    }

    public Optional<Patient> findPatient(String patientId) {
        return Optional.ofNullable(patients.get(patientId));
    }

    public void updatePatient(String patientId, String firstName, String lastName, int age,
                              String gender, String condition) {
        Patient patient = requirePatient(patientId);
        patient.updateDetails(firstName, lastName, age, gender, condition);
    }

    public void deletePatient(String patientId) {
        Patient patient = requirePatient(patientId);
        if (patient instanceof Inpatient inpatient && inpatient.getBedNumber() != null) {
            releaseBed(patientId);
        }
        patients.remove(patientId);
    }

    public void allocateBed(String patientId, String requestedBedNumber) {
        Patient patient = requirePatient(patientId);
        if (!(patient instanceof Inpatient inpatient)) {
            throw new IllegalStateException("Only inpatients may be allocated a bed.");
        }
        if (inpatient.getBedNumber() != null) {
            throw new IllegalStateException("This inpatient already has bed " + inpatient.getBedNumber() + ".");
        }
        if (getAvailableBeds().isEmpty()) {
            throw new IllegalStateException("No beds are available.");
        }
        Bed bed = requireBed(requestedBedNumber);
        if (bed.isOccupied()) {
            throw new IllegalStateException("Bed " + bed.getBedNumber() + " is already occupied.");
        }
        bed.assign(inpatient);
        inpatient.setBedNumber(bed.getBedNumber());
    }

    public void releaseBed(String patientId) {
        Patient patient = requirePatient(patientId);
        if (!(patient instanceof Inpatient inpatient) || inpatient.getBedNumber() == null) {
            throw new IllegalStateException("This patient does not have an allocated bed.");
        }
        Bed bed = requireBed(inpatient.getBedNumber());
        bed.release();
        inpatient.setBedNumber(null);
    }

    public List<Patient> getPatientsSortedById() {
        return patients.values().stream().sorted(Comparator.comparing(Patient::getPatientId)).toList();
    }

    public List<Patient> getPatientsSortedBySurname() {
        return patients.values().stream()
                .sorted(Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Patient::getPatientId)).toList();
    }

    public List<Bed> getAvailableBeds() { return beds.values().stream().filter(b -> !b.isOccupied()).toList(); }
    public List<Bed> getOccupiedBeds() { return beds.values().stream().filter(Bed::isOccupied).toList(); }
    public List<Bed> getAllBeds() { return new ArrayList<>(beds.values()); }
    public int getPatientCount() { return patients.size(); }
    public int getOccupiedBedCount() { return getOccupiedBeds().size(); }
    public double getOccupancyPercentage() { return 100.0 * getOccupiedBedCount() / BED_COUNT; }

    private Patient requirePatient(String id) {
        return findPatient(id).orElseThrow(() -> new IllegalArgumentException("Patient not found: " + id));
    }
    private Bed requireBed(String bedNumber) {
        String normalized = bedNumber == null ? "" : bedNumber.trim().toUpperCase(Locale.ROOT);
        Bed bed = beds.get(normalized);
        if (bed == null) throw new IllegalArgumentException("Invalid bed number. Use B01 to B20.");
        return bed;
    }
}
