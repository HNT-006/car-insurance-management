/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tools;

import java.time.LocalDate;
import models.Car;
import models.Insurance;
import tools.InputHelper;
import validator.CarValidator;
import validator.InsuranceValidator;
import validator.ValidationException;

/**
 *
 * @author NGOC THONG
 */
public class InputPrompter {

    private final InputHelper inputHelper;
    private final CarValidator carValidator;
    private final InsuranceValidator insValidator;

    public InputPrompter(InputHelper inputHelper,
            CarValidator carValidator,
            InsuranceValidator insValidator) {
        this.inputHelper = inputHelper;
        this.carValidator = carValidator;
        this.insValidator = insValidator;
    }

    public Car promptForNewCar() {
        System.out.println("\n--- ENTER NEW CAR INFORMATION ---");

        String licensePlate;
        while (true) {
            licensePlate = inputHelper.readString("Enter License Plate (e.g., 50H3-123.45): ");
            try {
                carValidator.checkLicensePlate(licensePlate, false);
                break;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }

        String owner = promptForCarOwner(null);
        String brand = promptForCarBrand(null);
        String registrationPlace = promptForRegistrationPlace(null);
        LocalDate registrationDate = promptForRegistrationDate(null);
        int vehicleValue = promptForVehicleValue(-1);
        int vehicleType = promptForVehicleType(-1);

        return new Car(licensePlate, owner, brand, registrationDate, registrationPlace, vehicleValue, vehicleType);
    }

    public Car promptForUpdateCar(Car existingCar) {
        System.out.println("\n--- UPDATE CAR INFORMATION ---");
        System.out.println("Note: Press [Enter] to skip and keep the current value.");

        String owner = promptForCarOwner(existingCar.getCarOwner());
        String brand = promptForCarBrand(existingCar.getCarBrand());
        String registrationPlace = promptForRegistrationPlace(existingCar.getRegistrationPlace());
        LocalDate registrationDate = promptForRegistrationDate(existingCar.getRegistrationDate());
        int vehicleValue = promptForVehicleValue(existingCar.getVehicleValue());
        int vehicleType = promptForVehicleType(existingCar.getVehicleType());

        return new Car(existingCar.getLicensePlate(), owner, brand, registrationDate, registrationPlace, vehicleValue, vehicleType);
    }

    public Insurance promptForNewInsurance() {
        System.out.println("\n--- ENTER NEW INSURANCE STATEMENT ---");

        String insuranceId;
        while (true) {
            insuranceId = inputHelper.readString("Enter Insurance ID (4-10 characters): ");
            try {
                insValidator.checkInsuranceId(insuranceId, false);
                break;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }

        String licensePlate;
        while (true) {
            licensePlate = inputHelper.readString("Enter License Plate to insure: ");
            try {
                insValidator.checkLicensePlate(licensePlate);
                break;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }

        String customerName;
        while (true) {
            customerName = inputHelper.readString("Enter Customer Name: ");
            try {
                insValidator.checkCustomerName(customerName);
                break;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }

        LocalDate establishedDate;
        while (true) {
            establishedDate = inputHelper.readDate("Enter Established Date (dd/MM/yyyy): ");
            try {
                insValidator.checkEstablishedDateAfterRegistration(establishedDate, licensePlate);
                break;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }

        int period;
        while (true) {
            period = inputHelper.readInt("Enter Insurance Period (12, 24, or 36 months): ");
            try {
                insValidator.checkPeriod(period);
                break;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }

        return new Insurance(insuranceId, establishedDate, licensePlate, customerName, period, 0.0);
    }

    private String promptForCarOwner(String currentValue) {
        while (true) {
            String owner = (currentValue == null)
                    ? inputHelper.readString("Enter Car Owner: ")
                    : inputHelper.readStringForUpdate("Enter Car Owner", currentValue);
            try {
                carValidator.checkCarOwner(owner);
                return owner;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private String promptForCarBrand(String currentValue) {
        while (true) {
            String brand = (currentValue == null)
                    ? inputHelper.readString("Enter Car Brand: ")
                    : inputHelper.readStringForUpdate("Enter Car Brand", currentValue);
            try {
                carValidator.checkCarBrand(brand);
                return brand;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private String promptForRegistrationPlace(String currentValue) {
        while (true) {
            String place = (currentValue == null)
                    ? inputHelper.readString("Enter Registration Place: ")
                    : inputHelper.readStringForUpdate("Enter Registration Place", currentValue);
            try {
                carValidator.checkRegistrationPlace(place);
                return place;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private LocalDate promptForRegistrationDate(LocalDate currentValue) {
        return (currentValue == null)
                ? inputHelper.readDate("Enter Registration Date (dd/MM/yyyy): ")
                : inputHelper.readDateForUpdate("Enter Registration Date", currentValue);
    }

    private int promptForVehicleValue(int currentValue) {
        while (true) {
            int value = (currentValue == -1)
                    ? inputHelper.readInt("Enter Vehicle Value (Must be > 999): ")
                    : inputHelper.readIntForUpdate("Enter Vehicle Value", currentValue);
            try {
                carValidator.checkVehicleValue(value);
                return value;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    private int promptForVehicleType(int currentValue) {
        while (true) {
            int type = (currentValue == -1)
                    ? inputHelper.readInt("Enter Vehicle Type (5, 7, or 9 seats): ")
                    : inputHelper.readIntForUpdate("Enter Vehicle Type", currentValue);
            try {
                carValidator.checkVehicleType(type);
                return type;
            } catch (ValidationException e) {
                System.err.println(e.getMessage());
            }
        }
    }
}
