package validator;

import models.Insurance;
import repository.InsuranceRepoInt;
import repository.CarRepoInt;
import java.time.LocalDate;
import models.Car;

public class InsuranceValidator implements Validator<Insurance> {

    private final InsuranceRepoInt insuranceRepo;
    private final CarRepoInt carRepo;

    public InsuranceValidator(InsuranceRepoInt insuranceRepo, CarRepoInt carRepo) {
        this.insuranceRepo = insuranceRepo;
        this.carRepo = carRepo;
    }

    // --- FIELD-BY-FIELD VALIDATION METHODS ---
    public void checkInsuranceId(String insuranceId, boolean isUpdate) throws ValidationException {
        if (insuranceId == null || !insuranceId.matches(INSURANCE_ID_REGEX)) {
            throw new ValidationException(">>> [!] ERROR: INVALID INSURANCE ID. MUST BE 4 TO 10 ALPHANUMERIC CHARACTERS.");
        }
        if (!isUpdate && insuranceRepo.exists(insuranceId)) {
            throw new ValidationException(">>> [!] ERROR: INSURANCE ID '" + insuranceId.toUpperCase() + "' ALREADY EXISTS IN THE SYSTEM.");
        }
    }

    public void checkEstablishedDate(Object establishedDate) throws ValidationException {
        if (establishedDate == null) {
            throw new ValidationException(">>> [!] ERROR: ESTABLISHED DATE CANNOT BE EMPTY.");
        }
    }

    public void checkEstablishedDateAfterRegistration(LocalDate establishedDate, String licensePlate) throws ValidationException {
        Car car = carRepo.find(licensePlate);
        if (car != null && !establishedDate.isAfter(car.getRegistrationDate())) {
            throw new ValidationException(">>> [!] ERROR: ESTABLISHED DATE MUST BE AFTER THE CAR REGISTRATION DATE ("
                    + car.getRegistrationDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ").");
        }
    }

    public void checkLicensePlate(String licensePlate) throws ValidationException {
        if (licensePlate == null || !licensePlate.matches(LICENSE_PLATE_REGEX)) {
            throw new ValidationException(">>> [!] ERROR: INVALID LICENSE PLATE FORMAT.");
        }
        if (!carRepo.exists(licensePlate)) {
            throw new ValidationException(">>> [!] ERROR: LICENSE PLATE DOES NOT EXIST. PLEASE ADD CAR INFORMATION FIRST.");
        }
    }

    public void checkCustomerName(String customerName) throws ValidationException {
        if (customerName == null || !customerName.matches(OWNER_NAME_REGEX)) {
            throw new ValidationException(">>> [!] ERROR: CUSTOMER NAME MUST BE 2 TO 35 ALPHABETIC CHARACTERS.");
        }
    }

    public void checkPeriod(int period) throws ValidationException {
        if (period != 12 && period != 24 && period != 36) {
            throw new ValidationException(">>> [!] ERROR: INSURANCE PERIOD MUST BE 12, 24, OR 36 MONTHS.");
        }
    }

    public void checkFee(double fee) throws ValidationException {
        if (fee <= 0) {
            throw new ValidationException(">>> [!] ERROR: INSURANCE FEE MUST BE GREATER THAN 0.");
        }
    }

    // --- OVERALL VALIDATE METHOD ---
    @Override
    public void validate(Insurance insurance, boolean isUpdate) throws ValidationException {
        if (insurance == null) {
            throw new ValidationException(">>> [!] ERROR: INSURANCE CONTRACT DATA CANNOT BE EMPTY.");
        }
        checkInsuranceId(insurance.getInsuranceId(), isUpdate);
        checkEstablishedDate(insurance.getEstablishedDate());
        checkLicensePlate(insurance.getLicensePlate());
        checkEstablishedDateAfterRegistration(insurance.getEstablishedDate(), insurance.getLicensePlate());
        checkCustomerName(insurance.getCustomerName());
        checkPeriod(insurance.getPeriod());
        checkFee(insurance.getFee());
    }
}
