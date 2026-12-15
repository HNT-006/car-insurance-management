package service;

import models.Car;
import models.Insurance;
import tools.FeeCalculator;
import tools.FileHandler;
import tools.sorter.RecordSorter;
import validator.ValidationException;
import tools.sorter.CarSorterField;
import tools.sorter.InsuranceSorterField;
import tools.sorter.SorterType;

import java.util.Map;
import java.util.Optional;
import java.util.List;
import java.util.stream.Collectors;
import repository.CarRepoInt;
import repository.InsuranceRepoInt;
import validator.Validator;
import java.util.Set;

public class CarInsuranceService {

    private static final String MSG_UNREGISTERED = ">>> [!] ERROR: UNREGISTERED VEHICLE.";
    private final CarRepoInt carRepo;
    private final InsuranceRepoInt insRepo;
    private final FileHandler fileHandler;
    private final RecordSorter recordSorter;
    private final FeeCalculator feeCalculator;
    private final Validator<Car> carValidator;
    private final Validator<Insurance> insuranceValidator;

    private boolean dirtyFlag = false;

    public CarInsuranceService(CarRepoInt carRepo,
            InsuranceRepoInt insRepo,
            FileHandler fileHandler,
            RecordSorter recordSorter,
            FeeCalculator feeCalculator,
            Validator<Car> carValidator,
            Validator<Insurance> insuranceValidator) {
        this.carRepo = carRepo;
        this.insRepo = insRepo;
        this.fileHandler = fileHandler;
        this.recordSorter = recordSorter;
        this.feeCalculator = feeCalculator;
        this.carValidator = carValidator;
        this.insuranceValidator = insuranceValidator;
    }

    // =========================================================================
    // CAR FUNCTIONALITIES
    // =========================================================================
    public boolean isDirty() {
        return dirtyFlag;
    }

    public void addCar(Car car) {
        carValidator.validate(car, false);
        carRepo.add(car);
        dirtyFlag = true;
    }

    public Car findCar(String licensePlate) throws ValidationException {
        Car car = carRepo.find(licensePlate);
        if (car == null) {
            throw new ValidationException(MSG_UNREGISTERED);
        }
        return car;
    }

    public void updateCar(String licensePlate, Car updatedCar) throws ValidationException {
        Car existingCar = carRepo.find(licensePlate);
        if (existingCar == null) {
            throw new ValidationException(MSG_UNREGISTERED);
        }
        if (updatedCar == null || !licensePlate.equalsIgnoreCase(updatedCar.getLicensePlate())) {
            throw new ValidationException(">>> [!] ERROR: LICENSE PLATE CANNOT BE CHANGED DURING UPDATE.");
        }

        carValidator.validate(updatedCar, true);
        carRepo.update(licensePlate, updatedCar);
        dirtyFlag = true;
    }

    public void deleteCar(String licensePlate) throws ValidationException {
        Car existingCar = carRepo.find(licensePlate);
        if (existingCar == null) {
            throw new ValidationException(MSG_UNREGISTERED);
        }

        if (insRepo.existByLicensePlate(licensePlate)) {
            throw new ValidationException(">>> [!] CANNOT DELETE: THIS CAR HAS AN ACTIVE INSURANCE CONTRACT.");
        }

        carRepo.delete(licensePlate);
        dirtyFlag = true;
    }

    public void addInsurance(Insurance insurance) throws ValidationException {
        Car car = carRepo.find(insurance.getLicensePlate());
        if (car == null) {
            throw new ValidationException(">>> [!] ERROR: LICENSE PLATE DOES NOT EXIST. PLEASE ADD CAR INFORMATION FIRST.");
        }

        insurance.setFee(feeCalculator.calculateFee(car, insurance.getPeriod()));
        insuranceValidator.validate(insurance, false);

        insRepo.add(insurance);
        dirtyFlag = true;
    }

    public List<Insurance> getInsuranceReport(int year, InsuranceSorterField field, SorterType type) {
        List<Insurance> filteredList = insRepo.display().stream()
                .filter(ins -> ins.getEstablishedDate().getYear() == year)
                .collect(Collectors.toList());

        return recordSorter.sort(filteredList, field, type);
    }

    public List<Car> getUninsuredCarsReport(CarSorterField field, SorterType type) {
        Set<String> insuredPlates = insRepo.display().stream()
                .map(ins -> ins.getLicensePlate().toUpperCase())
                .collect(Collectors.toSet());

        List<Car> uninsuredCars = carRepo.display().stream()
                .filter(car -> !insuredPlates.contains(car.getLicensePlate().toUpperCase()))
                .collect(Collectors.toList());

        return recordSorter.sort(uninsuredCars, field, type);
    }

    public boolean saveData() {
        if (!fileHandler.saveAll(carRepo.display(), insRepo.display())) {
            return false;
        }
        dirtyFlag = false;
        return true;
    }

    public boolean loadData() {
        Optional<Map<String, Car>> cars = fileHandler.loadCars();
        Optional<Map<String, Insurance>> insurances = fileHandler.loadInsurances();

        if (!cars.isPresent() || !insurances.isPresent()) {
            return false;
        }

        carRepo.replaceAll(cars.get());
        insRepo.replaceAll(insurances.get());
        dirtyFlag = false;
        return true;
    }
}
