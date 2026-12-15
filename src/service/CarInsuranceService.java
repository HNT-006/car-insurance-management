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

public class CarInsuranceService {

    private final CarRepoInt carRepo;
    private final InsuranceRepoInt insRepo;
    private final FileHandler fileHandler;
    private final RecordSorter recordSorter;
    private final FeeCalculator feeCalculator;

    private boolean dirtyFlag = false;

    public CarInsuranceService(CarRepoInt carRepo,
                               InsuranceRepoInt insRepo,
                               FileHandler fileHandler,
                               RecordSorter recordSorter,
                               FeeCalculator feeCalculator) {
        this.carRepo = carRepo;
        this.insRepo = insRepo;
        this.fileHandler = fileHandler;
        this.recordSorter = recordSorter;
        this.feeCalculator = feeCalculator;
    }

    public boolean isDirty() {
        return dirtyFlag;
    }

    // =========================================================================
    // CAR FUNCTIONALITIES
    // =========================================================================
    public void addCar(Car car) {
        carRepo.add(car);
        dirtyFlag = true;
    }

    public Car findCar(String licensePlate) throws ValidationException {
        Car car = carRepo.find(licensePlate);
        if (car == null) {
            throw new ValidationException("UNREGISTERED VEHICLE");
        }
        return car;
    }

    public void updateCar(String licensePlate, Car updatedCar) throws ValidationException {
        Car existingCar = carRepo.find(licensePlate);
        if (existingCar == null) {
            throw new ValidationException("UNREGISTERED VEHICLE");
        }

        carRepo.update(licensePlate, updatedCar);
        dirtyFlag = true;
    }

    public void deleteCar(String licensePlate) throws ValidationException {
        Car existingCar = carRepo.find(licensePlate);
        if (existingCar == null) {
            throw new ValidationException("UNREGISTERED VEHICLE");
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

        double calculatedFee = feeCalculator.calculateFee(car, insurance.getPeriod());
        insurance.setFee(calculatedFee);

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
        List<Car> uninsuredCars = carRepo.display().stream()
                .filter(car -> !insRepo.existByLicensePlate(car.getLicensePlate()))
                .collect(Collectors.toList());

        return recordSorter.sort(uninsuredCars, field, type);
    }

    public boolean saveData() {
        boolean isCarsSaved = fileHandler.saveCars(carRepo.display());
        boolean isInsurancesSaved = fileHandler.saveInsurances(insRepo.display());

        if (isCarsSaved && isInsurancesSaved) {
            dirtyFlag = false;
            return true;
        }

        return false;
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