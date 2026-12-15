package tools;

import models.Car;
import validator.ValidationException;

public class FeeCalculator {

    public double calculateFee(Car car, int period) {
        if (car == null) {
            throw new ValidationException(">>> [!] ERROR: CAR INFORMATION NOT FOUND FOR FEE CALCULATION.");
        }
        
        double vehicleValue = car.getVehicleValue();
        
        // INSURANCE FEE IS CALCULATED BASED ON THE INSURANCE PERIOD (12, 24, OR 36 MONTHS).
        switch (period) {
            case 12:
                // 25% OF VEHICLE VALUE IF PERIOD IS 12 MONTHS.
                return vehicleValue * 0.25;
            case 24:
                // 20% OF VEHICLE VALUE MULTIPLIED BY 2 IF PERIOD IS 24 MONTHS.
                return vehicleValue * 0.20 * 2;
            case 36:
                // 15% OF VEHICLE VALUE MULTIPLIED BY 3 IF PERIOD IS 36 MONTHS.
                return vehicleValue * 0.15 * 3;
            default:
                throw new ValidationException(">>> [!] ERROR: INVALID INSURANCE PERIOD.");
        }
    }
}