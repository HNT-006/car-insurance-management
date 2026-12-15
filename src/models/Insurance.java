/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 *
 * @author NGOC THONG
 */
public class Insurance implements Serializable {

    private static final long serialVersionUID = 1L;

    private String insuranceId; //HashMap ==> Key
    private LocalDate establishedDate; //Unique
    private String licensePlate; //FK
    private String customerName;
    private int period; // In {12, 24, 36}
    private double fee; //Calculate automatically by the value of Car + period

    public Insurance() {
    }

    public Insurance(String insuranceId, LocalDate establishedDate, String licensePlate, String customerName, int period, double fee) {
        this.insuranceId = insuranceId;
        this.establishedDate = establishedDate;
        this.licensePlate = licensePlate;
        this.customerName = customerName;
        this.period = period;
        this.fee = fee;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDate getEstablishedDate() {
        return establishedDate;
    }

    public double getFee() {
        return fee;
    }

    public String getInsuranceId() {
        return insuranceId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public int getPeriod() {
        return period;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setEstablishedDate(LocalDate establishedDate) {
        this.establishedDate = establishedDate;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public void setPeriod(int period) {
        this.period = period;
    }

    @Override
    public String toString() {
        return String.format(
                "\n  %-20s: %s"
                + "\n  %-20s: %s"
                + "\n  %-20s: %s"
                + "\n  %-20s: %s"
                + "\n  %-20s: %d"
                + "\n  %-20s: %.2f",
                "Insurance Id", insuranceId,
                "Established Date", establishedDate.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                "License Plate", licensePlate,
                "Customer Name", customerName,
                "Period", period,
                "Fee", fee
        );
    }

    @Override
    public int hashCode() {
        int hash = 5;
        hash = 17 * hash + Objects.hashCode(this.insuranceId);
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
        final Insurance other = (Insurance) obj;
        return Objects.equals(this.insuranceId, other.insuranceId);
    }

}
