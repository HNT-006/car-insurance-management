package controller;

import models.Car;
import models.Insurance;
import service.CarInsuranceService;
import tools.InputHelper;
import tools.InputPrompter;
import tools.OutputFormatter;
import tools.sorter.CarSorterField;
import tools.sorter.InsuranceSorterField;
import tools.sorter.SorterType;
import validator.ValidationException;
import java.util.NoSuchElementException;
import java.util.List;

public class Controller {

    private final CarInsuranceService service;
    private final InputHelper inputHelper;
    private final InputPrompter prompter;
    private final OutputFormatter outputFormatter;

    public Controller(CarInsuranceService service, InputHelper inputHelper, InputPrompter prompter, OutputFormatter outputFormatter) {
        this.service = service;
        this.inputHelper = inputHelper;
        this.prompter = prompter;
        this.outputFormatter = outputFormatter;
    }

    private void printMainMenu() {
        System.out.println("\n============================================");
        System.out.println("        CAR INSURANCE MANAGEMENT");
        System.out.println("============================================");
        System.out.println(" 1. Add car information");
        System.out.println(" 2. Find a car");
        System.out.println(" 3. Update a car");
        System.out.println(" 4. Delete a car");
        System.out.println(" 5. Add an insurance statement");
        System.out.println(" 6. List of insurance statements");
        System.out.println(" 7. Report on uninsured cars");
        System.out.println(" 8. Save data");
        System.out.println(" 9. Load data");
        System.out.println(" 10. Quit");
        System.out.println("============================================");
    }

    private boolean loadOnStartup() {
        if (service.loadData()) {
            return true;
        }
        System.err.println(">>> [!] WARNING: Could not read existing data files. Saving later will OVERWRITE them.");
        return inputHelper.readConfirmation("Continue with empty data?");
    }

    public void run() {
        try {
            if (!loadOnStartup()) {
                return;
            }
            mainLoop();
        } catch (NoSuchElementException e) {
            System.err.println("\n>>> [!] INPUT STREAM CLOSED. EXITING.");
            if (service.isDirty()) {
                System.err.println(">>> [!] UNSAVED CHANGES WERE DISCARDED.");
            }
        } finally {
            inputHelper.close();
        }
    }

    private void mainLoop() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = inputHelper.readInt("Select an option (1-10): ");

            try {
                switch (choice) {
                    case 1:
                        addCarFlow();
                        break;
                    case 2:
                        findCarFlow();
                        break;
                    case 3:
                        updateCarFlow();
                        break;
                    case 4:
                        deleteCarFlow();
                        break;
                    case 5:
                        addInsuranceFlow();
                        break;
                    case 6:
                        listInsurancesFlow();
                        break;
                    case 7:
                        reportUninsuredFlow();
                        break;
                    case 8:
                        saveDataFlow();
                        break;
                    case 9:
                        loadDataFlow();
                        break;
                    case 10:
                        running = quitFlow();
                        break;
                    default:
                        System.err.println(">>> [!] INVALID OPTION. Please choose between 1 and 10.");
                }
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            } catch (NoSuchElementException e) {
                throw e;

            } catch (Exception e) {
                System.err.println(">>> [!] SYSTEM ERROR: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }
// --- FUNCTION 1: Add Car ---

    private void addCarFlow() {
        boolean continueAdding;
        do {
            Car newCar = prompter.promptForNewCar();
            service.addCar(newCar);
            System.out.println(">>> [+] Car added successfully.");

            continueAdding = inputHelper.readConfirmation("Do you want to add another car?");
        } while (continueAdding);
    }

    // --- FUNCTION 2: Find Car ---
    private void findCarFlow() {
        String licensePlate = inputHelper.readString("Enter License Plate to find: ");
        Car car = service.findCar(licensePlate.toUpperCase());
        outputFormatter.printCarInfo(car);
    }

    // --- FUNCTION 3: Update Car ---
    private void updateCarFlow() {
        String licensePlate = inputHelper.readString("Enter License Plate to update: ");
        Car existingCar = service.findCar(licensePlate);

        Car updatedCar = prompter.promptForUpdateCar(existingCar);
        service.updateCar(licensePlate, updatedCar);
        System.out.println(">>> [+] Car updated successfully.");
        System.out.println();
        outputFormatter.printCarInfo(updatedCar);
    }

    // --- FUNCTION 4: Delete Car ---
    private void deleteCarFlow() {
        String licensePlate = inputHelper.readString("Enter License Plate to delete: ");
        Car existingCar = service.findCar(licensePlate);

        outputFormatter.printCarInfo(existingCar);
        boolean confirm = inputHelper.readConfirmation("Are you sure you want to delete this car?");
        if (confirm) {
            service.deleteCar(licensePlate);
            System.out.println(">>> [+] Car deleted successfully.");
        } else {
            System.out.println(">>> [i] Deletion cancelled.");
        }
    }

    // --- FUNCTION 5: Add Insurance ---
    private void addInsuranceFlow() {
        boolean continueAdding;
        do {
            Insurance newIns = prompter.promptForNewInsurance();
            service.addInsurance(newIns);
            System.out.println(">>> [+] Insurance statement added successfully.");

            continueAdding = inputHelper.readConfirmation("Do you want to add another insurance statement?");
        } while (continueAdding);
    }

    // --- FUNCTION 6: List Insurances ---
    private void listInsurancesFlow() {
        int year = inputHelper.readIntInRange("Enter year to filter (e.g., 2023): ", 1, 9999);
        InsuranceSorterField field = getInsuranceSorterField();
        SorterType type = getSorterType();

        List<Insurance> report = service.getInsuranceReport(year, field, type);
        outputFormatter.printInsuranceReport(report, year, field, type);
    }

    // --- FUNCTION 7: Report Uninsured ---
    private void reportUninsuredFlow() {
        CarSorterField field = getCarSorterField();
        SorterType type = getSorterType();

        List<Car> report = service.getUninsuredCarsReport(field, type);
        outputFormatter.printUninsuredCarsReport(report, field, type);
    }

    // --- FUNCTION 8: Save Data ---
    private void saveDataFlow() {
        if (service.saveData()) {
            System.out.println(">>> [+] Data saved to files successfully.");
        } else {
            System.err.println(">>> [!] Failed to save data.");
        }
    }

    // --- FUNCTION 9: Load Data ---
    private void loadDataFlow() {
        if (service.isDirty()) {
            System.out.println("\n>>> [!] WARNING: Loading will overwrite your unsaved changes.");
            boolean confirm = inputHelper.readConfirmation("Are you sure you want to load?");
            if (!confirm) {
                System.out.println(">>> [i] Load cancelled.");
                return;
            }
        }

        if (service.loadData()) {
            System.out.println(">>> [+] Data loaded from files successfully.");
        } else {
            System.err.println(">>> [!] Failed to load data. Data in memory is unchanged.");
        }
    }

    // --- FUNCTION 10: Quit ---
    private boolean quitFlow() {
        boolean confirm = inputHelper.readConfirmation("Are you sure you want to quit?");
        if (!confirm) {
            return true;
        }

        if (service.isDirty()) {
            System.out.println("\n>>> [!] WARNING: You have unsaved changes.");
            boolean saveBeforeQuit = inputHelper.readConfirmation("Do you want to save data before exiting?");
            if (saveBeforeQuit) {
                if (service.saveData()) {
                    System.out.println(">>> [+] Data saved.");
                } else {
                    System.err.println(">>> [!] Save failed. Returning to menu so you do not lose data.");
                    return true;
                }
            }
        }

        inputHelper.close();
        System.out.println(">>> Exiting system. Goodbye!");
        return false;
    }

    // =========================================================================
    // SUB-MENU HELPERS
    // =========================================================================
    private SorterType getSorterType() {
        System.out.println("\nSelect Sort Type:");
        System.out.println(" 1. Ascending (ASC)");
        System.out.println(" 2. Descending (DESC)");
        while (true) {
            int choice = inputHelper.readInt("Enter choice (1-2): ");
            if (choice == 1) {
                return SorterType.ASC;
            }
            if (choice == 2) {
                return SorterType.DESC;
            }
            System.err.println(">>> [!] Invalid choice.");
        }
    }

    private InsuranceSorterField getInsuranceSorterField() {
        System.out.println("\nSelect Field to Sort (Insurance):");
        System.out.println(" 1. Insurance ID");
        System.out.println(" 2. Established Date");
        System.out.println(" 3. License Plate");
        System.out.println(" 4. Customer Name");
        System.out.println(" 5. Insurance Period");
        System.out.println(" 6. Insurance Fee");
        while (true) {
            int choice = inputHelper.readInt("Enter choice (1-6): ");
            switch (choice) {
                case 1:
                    return InsuranceSorterField.INSURANCE_ID;
                case 2:
                    return InsuranceSorterField.ESTABLISHED_DATE;
                case 3:
                    return InsuranceSorterField.LICENSE_PLATE;
                case 4:
                    return InsuranceSorterField.CUSTOMER_NAME;
                case 5:
                    return InsuranceSorterField.PERIOD;
                case 6:
                    return InsuranceSorterField.FEE;
                default:
                    System.err.println(">>> [!] Invalid choice.");
            }
        }
    }

    private CarSorterField getCarSorterField() {
        System.out.println("\nSelect Field to Sort (Car):");
        System.out.println(" 1. License Plate");
        System.out.println(" 2. Vehicle Owner");
        System.out.println(" 3. Registration Date");
        System.out.println(" 4. Vehicle Type");
        System.out.println(" 5. Vehicle Value");
        while (true) {
            int choice = inputHelper.readInt("Enter choice (1-5): ");
            switch (choice) {
                case 1:
                    return CarSorterField.LICENSE_PLATE;
                case 2:
                    return CarSorterField.CAR_OWNER;
                case 3:
                    return CarSorterField.REGISTRATION_DATE;
                case 4:
                    return CarSorterField.VEHICLE_TYPE;
                case 5:
                    return CarSorterField.VEHICLE_VALUE;
                default:
                    System.err.println(">>> [!] Invalid choice.");
            }
        }
    }
}
