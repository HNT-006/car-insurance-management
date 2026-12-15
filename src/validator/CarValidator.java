package validator;

import models.Car;
import repository.CarRepoInt;

public class CarValidator implements Validator<Car> {

    private final CarRepoInt carRepo;

    public CarValidator(CarRepoInt carRepo) {
        this.carRepo = carRepo;
    }

    // --- FIELD-BY-FIELD VALIDATION METHODS ---

    public void checkLicensePlate(String licensePlate, boolean isUpdate) throws ValidationException {
        if (licensePlate == null || !licensePlate.matches(LICENSE_PLATE_REGEX)) {
            throw new ValidationException(">>> [!] ERROR: INVALID LICENSE PLATE FORMAT (E.G., 50H3-123.45).");
        }
        if (!isUpdate && carRepo.exists(licensePlate)) {
            throw new ValidationException(">>> [!] ERROR: LICENSE PLATE '" + licensePlate.toUpperCase() + "' ALREADY EXISTS IN THE SYSTEM.");
        }
    }

    public void checkCarOwner(String owner) throws ValidationException {
        if (owner == null || !owner.matches(OWNER_NAME_REGEX)) {
            throw new ValidationException(">>> [!] ERROR: INVALID CAR OWNER NAME. MUST BE BETWEEN 2 AND 35 ALPHABETIC CHARACTERS.");
        }
    }

    public void checkCarBrand(String brand) throws ValidationException {
        if (brand == null || brand.trim().isEmpty()) {
            throw new ValidationException(">>> [!] ERROR: CAR BRAND CANNOT BE EMPTY.");
        }
    }

    public void checkRegistrationDate(Object registrationDate) throws ValidationException {
        if (registrationDate == null) {
            throw new ValidationException(">>> [!] ERROR: REGISTRATION DATE CANNOT BE EMPTY.");
        }
    }

    public void checkRegistrationPlace(String place) throws ValidationException {
        if (place == null || place.trim().isEmpty()) {
            throw new ValidationException(">>> [!] ERROR: REGISTRATION PLACE CANNOT BE EMPTY.");
        }
    }

    public void checkVehicleValue(int value) throws ValidationException {
        if (value <= 999) {
            throw new ValidationException(">>> [!] ERROR: VEHICLE VALUE MUST BE GREATER THAN 999.");
        }
    }

    public void checkVehicleType(int type) throws ValidationException {
        if (type != 5 && type != 7 && type != 9) {
            throw new ValidationException(">>> [!] ERROR: INVALID VEHICLE TYPE. ONLY 5, 7, OR 9 SEATER CARS ARE ACCEPTED.");
        }
    }

    // --- OVERALL VALIDATE METHOD ---

    @Override
    public void validate(Car car, boolean isUpdate) throws ValidationException {
        if (car == null) {
            throw new ValidationException(">>> [!] ERROR: CAR DATA CANNOT BE EMPTY.");
        }
        checkLicensePlate(car.getLicensePlate(), isUpdate);
        checkCarOwner(car.getCarOwner());
        checkCarBrand(car.getCarBrand());
        checkRegistrationPlace(car.getRegistrationPlace());
        checkRegistrationDate(car.getRegistrationDate());
        checkVehicleValue(car.getVehicleValue());
        checkVehicleType(car.getVehicleType());
    }
}