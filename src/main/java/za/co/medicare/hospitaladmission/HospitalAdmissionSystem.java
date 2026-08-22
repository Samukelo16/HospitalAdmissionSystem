package za.co.medicare.hospitaladmission;

import java.util.List;
import java.util.Scanner;


public final class HospitalAdmissionSystem {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final HospitalWard WARD = new HospitalWard();

    private HospitalAdmissionSystem() { }

    public static void main(String[] args) {
        System.out.println("=== MediCare Hospital Patient Admission System ===");
        boolean running = true;
        while (running) {
            printMenu();
            switch (read("Choose an option: ")) {
                case "1" -> registerPatient();
                case "2" -> searchPatient();
                case "3" -> updatePatient();
                case "4" -> deletePatient();
                case "5" -> displayPatients();
                case "6" -> allocateBed();
                case "7" -> releaseBed();
                case "8" -> displayWardLayout();
                case "9" -> displayAvailableBeds();
                case "10" -> displayOccupiedBeds();
                case "11" -> displayReport();
                case "0" -> running = false;
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println("\n1. Register patient\n2. Search patient\n3. Update patient\n4. Delete patient");
        System.out.println("5. Display patients\n6. Allocate bed\n7. Release bed\n8. Display ward layout");
        System.out.println("9. Display available beds\n10. Display occupied beds\n11. Ward report\n0. Exit");
    }

    private static void registerPatient() {
        try {
            String id = read("Patient ID: ");
            String firstName = read("First name: ");
            String lastName = read("Last name: ");
            int age = readInt("Age: ");
            String gender = read("Gender: ");
            String condition = read("Medical condition: ");
            PatientCategory category = readCategory();
            Patient patient = category == PatientCategory.INPATIENT
                    ? new Inpatient(id, firstName, lastName, age, gender, condition, "Ward 1")
                    : new Patient(id, firstName, lastName, age, gender, condition, category);
            WARD.registerPatient(patient);
            System.out.println("Patient registered successfully.");
        } catch (IllegalArgumentException ex) { System.out.println("Error: " + ex.getMessage()); }
    }

    private static void searchPatient() {
        String id = read("Patient ID: ");
        WARD.findPatient(id).ifPresentOrElse(p -> System.out.println(p.displayDetails()),
                () -> System.out.println("Patient not found."));
    }

    private static void updatePatient() {
        try {
            String id = read("Patient ID: ");
            WARD.updatePatient(id, read("First name: "), read("Last name: "), readInt("Age: "),
                    read("Gender: "), read("Medical condition: "));
            System.out.println("Patient updated successfully.");
        } catch (IllegalArgumentException ex) { System.out.println("Error: " + ex.getMessage()); }
    }

    private static void deletePatient() {
        try { WARD.deletePatient(read("Patient ID: ")); System.out.println("Patient deleted successfully."); }
        catch (IllegalArgumentException ex) { System.out.println("Error: " + ex.getMessage()); }
    }

    private static void displayPatients() {
        String order = read("Sort by (1) Patient ID or (2) surname: ");
        List<Patient> patients = "2".equals(order) ? WARD.getPatientsSortedBySurname() : WARD.getPatientsSortedById();
        if (patients.isEmpty()) System.out.println("No registered patients.");
        else patients.forEach(p -> System.out.println(p.displayDetails()));
    }

    private static void allocateBed() {
        try {
            if (WARD.getAvailableBeds().isEmpty()) { System.out.println("No beds are available."); return; }
            WARD.allocateBed(read("Inpatient ID: "), read("Bed number (B01-B20): "));
            System.out.println("Bed allocated successfully.");
        } catch (IllegalArgumentException | IllegalStateException ex) { System.out.println("Error: " + ex.getMessage()); }
    }

    private static void releaseBed() {
        try { WARD.releaseBed(read("Inpatient ID: ")); System.out.println("Bed released successfully."); }
        catch (IllegalArgumentException | IllegalStateException ex) { System.out.println("Error: " + ex.getMessage()); }
    }

    private static void displayWardLayout() {
        System.out.println("\nWard 1 layout (Available / Occupied):");
        List<Bed> beds = WARD.getAllBeds();
        for (int i = 0; i < beds.size(); i++) {
            Bed bed = beds.get(i);
            System.out.printf("%-18s", bed.getBedNumber() + (bed.isOccupied() ? " [Occupied]" : " [Available]"));
            if ((i + 1) % 5 == 0) System.out.println();
        }
    }

    private static void displayAvailableBeds() {
        System.out.println("Available beds: " + WARD.getAvailableBeds().stream().map(Bed::getBedNumber).toList());
    }

    private static void displayOccupiedBeds() {
        if (WARD.getOccupiedBeds().isEmpty()) System.out.println("No occupied beds.");
        else WARD.getOccupiedBeds().forEach(b -> System.out.println(b.getBedNumber() + " - " + b.getPatient().displayDetails()));
    }

    private static void displayReport() {
        System.out.println("\n=== Ward Report ===");
        System.out.println("Registered patients: " + WARD.getPatientCount());
        System.out.println("Occupied beds: " + WARD.getOccupiedBedCount() + " of " + HospitalWard.BED_COUNT);
        System.out.printf("Ward occupancy: %.1f%%%n", WARD.getOccupancyPercentage());
        displayAvailableBeds();
        displayOccupiedBeds();
    }

    private static PatientCategory readCategory() {
        while (true) {
            try { return PatientCategory.valueOf(read("Category (INPATIENT, OUTPATIENT, EMERGENCY): ").trim().toUpperCase()); }
            catch (IllegalArgumentException ex) { System.out.println("Enter INPATIENT, OUTPATIENT, or EMERGENCY."); }
        }
    }
    private static int readInt(String prompt) {
        while (true) try { return Integer.parseInt(read(prompt)); }
        catch (NumberFormatException ex) { System.out.println("Enter a whole number."); }
    }
    private static String read(String prompt) { System.out.print(prompt); return INPUT.nextLine().trim(); }
}
