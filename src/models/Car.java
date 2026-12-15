/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.time.LocalDate;
import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 *
 * @author NGOC THONG
 */
public class Car implements Serializable {
        private static final long serialVersionUID = 1L;

    private String licensePlate; //Unique ==> HashMap: Key
    private String carOwner; // In [2, 35]
    private String carBrand;
    private LocalDate registrationDate; //Valid Date format (dd/MM/yyyy)
    private String registrationPlace;
    private int vehicleValue; //Over 999
    private int vehicleType; //5, 7 or 9 seats

    public Car() {
    }

    public Car(String licensePlate, String carOwner, String carBrand, LocalDate registrationDate, String registrationPlace, int vehicleValue, int vehicleType) {
        this.licensePlate = licensePlate;
        this.carOwner = carOwner;
        this.carBrand = carBrand;
        this.registrationDate = registrationDate;
        this.registrationPlace = registrationPlace;
        this.vehicleValue = vehicleValue;
        this.vehicleType = vehicleType;
    }

    public String getCarBrand() {
        return carBrand;
    }

    public String getRegistrationPlace() {
        return registrationPlace;
    }

    public String getCarOwner() {
        return carOwner;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public int getVehicleType() {
        return vehicleType;
    }

    public int getVehicleValue() {
        return vehicleValue;
    }

    public void setCarOwner(String carOwner) {
        this.carOwner = carOwner;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public void setVehicleType(int vehicleType) {
        this.vehicleType = vehicleType;
    }

    public void setVehicleValue(int vehicleValue) {
        this.vehicleValue = vehicleValue;
    }

    public void setCarBrand(String carBrand) {
        this.carBrand = carBrand;
    }

    public void setRegistrationPlace(String registrationPlace) {
        this.registrationPlace = registrationPlace;
    }

    @Override
    public String toString() {
        return String.format(
                  "\n  %-20s: %s"
                + "\n  %-20s: %s"
                + "\n  %-20s: %s"
                + "\n  %-20s: %d seats"
                + "\n  %-20s: %d"
                + "\n  %-20s: %s"
                + "\n  %-20s: %s",
                "License Plate", licensePlate,
                "Car Owner", carOwner,
                "Car Brand", carBrand,
                "Vehicle Type", vehicleType,
                "Vehicle Value", vehicleValue,
                "Registration Date", registrationDate.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                "Registration Place", registrationPlace
        );
    }

    /*hashCode() và equals() được sinh tư động bởi IDE*/
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 71 * hash + Objects.hashCode(this.licensePlate);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final Car other = (Car) obj;
        return Objects.equals(this.licensePlate, other.licensePlate);
    }

}
