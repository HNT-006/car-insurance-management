/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tools.sorter;

import java.util.Comparator;
import models.Car;

/**
 *
 * @author NGOC THONG
 */
// private String licensePlate; //Unique ==> HashMap: Key **
//    private String carOwner; // In [2, 35] **
//    private String carBrand;
//    private LocalDate registrationDate; **
//    private String registrationPlace;//Valid Date format (dd/MM/yyyy)
//    private int vehicleValue; //Over 999 ** 
//    private int vehicleType; //5, 7 or 9 seats **
//
//AME_STUDENT(Comparator.comparing(Student::getName)),
public enum CarSorterField implements SorterField<Car> {
    LICENSE_PLATE(Comparator.comparing(Car::getLicensePlate, String.CASE_INSENSITIVE_ORDER)),
    CAR_OWNER(Comparator.comparing(Car::getCarOwner, String.CASE_INSENSITIVE_ORDER)),
    REGISTRATION_DATE(Comparator.comparing(Car::getRegistrationDate)),
    VEHICLE_VALUE(Comparator.comparingInt(Car::getVehicleValue)),
    VEHICLE_TYPE(Comparator.comparingInt(Car::getVehicleType));

    private final Comparator<Car> comparator;

    private CarSorterField(Comparator<Car> comparator) {
        this.comparator = comparator;
    }

    @Override
    public Comparator<Car> getComparator() {
        return comparator;
    }
}
