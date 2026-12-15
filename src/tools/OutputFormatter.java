package tools;

import models.Car;
import models.Insurance;
import tools.sorter.CarSorterField;
import tools.sorter.InsuranceSorterField;
import tools.sorter.SorterType;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * OutputFormatter — CHỈ chịu trách nhiệm format và print ra console.
 *
 * Sau refactor:
 *  - KHÔNG inject repo, KHÔNG inject sorter.
 *  - Mọi fetch/filter/sort do Service xử lý trước.
 *  - Các method nhận List đã xử lý sẵn → chỉ lo trình bày.
 *
 * Single Responsibility: "Tôi chỉ biết cách in — không biết data đến từ đâu."
 */
public class OutputFormatter {

    // ── Constants ─────────────────────────────────────────────────────────────
    private static final Locale DISPLAY_LOCALE = Locale.US;

    private static final DateTimeFormatter DISPLAY_DATE
            = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Insurance report columns: No | Id | Date | Plate | Customer | Period | Fee
    private static final String INS_FMT
            = "| %-4s | %-13s | %-16s | %-13s | %-20s | %-6s | %-14s |%n";
    private static final String INS_SEP
            = "+------+---------------+------------------+---------------+----------------------+--------+----------------+";

    // Uninsured cars columns: No | Plate | RegDate | Owner | Brand | Type | Value
    private static final String CAR_FMT
            = "| %-4s | %-13s | %-17s | %-15s | %-12s | %-12s | %-12s |%n";
    private static final String CAR_SEP
            = "+------+---------------+-------------------+-----------------+--------------+--------------+--------------+";

    // ── Constructor ───────────────────────────────────────────────────────────
    /*Không cần inject gì — OutputFormatter không phụ thuộc vào bất kỳ dependency nào.
      Service chuẩn bị data xong mới gọi OutputFormatter để in.*/
    public OutputFormatter() {}

    // ── Function 6: Insurance Statements Report ───────────────────────────────
    /**
     * Nhận List<Insurance> đã được filter theo year và sort bởi Service.
     * Nhiệm vụ ở đây: in header + in từng row.
     *
     * @param sorted  List đã filter + sort — Service truyền vào
     * @param year    Dùng để in header "From 01/01/year To 12/31/year"
     * @param field   Dùng để in "Sorted by: ..."
     * @param type    Dùng để in "Sort type: ASC/DESC"
     */
    public void printInsuranceReport(List<Insurance> sorted,
                                     int year,
                                     InsuranceSorterField field,
                                     SorterType type) {

        // ── Header ────────────────────────────────────────────────────────
        LocalDate from = LocalDate.of(year, 1, 1);
        LocalDate to   = LocalDate.of(year, 12, 31);

        System.out.println();
        System.out.println("Report    : INSURANCE STATEMENTS");
        System.out.printf ("From      : %s  To: %s%n",
                from.format(DISPLAY_DATE), to.format(DISPLAY_DATE));
        System.out.println();
        System.out.println("Sorted by : " + toDisplayName(field));
        System.out.println("Sort type : " + type.name());
        System.out.println();

        System.out.println(INS_SEP);
        System.out.printf(INS_FMT,
                "No.", "Insurance Id", "Established Date",
                "License Plate", "Customer Name", "Period", "Insurance Fee");
        System.out.println(INS_SEP);

        // ── Rows ──────────────────────────────────────────────────────────
        if (sorted.isEmpty()) {
            System.out.println("  [No insurance statements found for year " + year + "]");
        } else {
            for (int i = 0; i < sorted.size(); i++) {
                Insurance ins = sorted.get(i);
                System.out.printf(INS_FMT,
                        i + 1,
                        ins.getInsuranceId(),
                        ins.getEstablishedDate().format(DISPLAY_DATE),
                        ins.getLicensePlate(),
                        ins.getCustomerName(),
                        ins.getPeriod(),
                        formatCurrency(ins.getFee()));
            }
        }

        System.out.println(INS_SEP);
        System.out.println();
    }

    // ── Function 7: Uninsured Cars Report ────────────────────────────────────
    /**
     * Nhận List<Car> đã được filter (chỉ xe chưa có insurance) và sort bởi Service.
     *
     * @param sorted  List đã filter + sort — Service truyền vào
     * @param field   Dùng để in "Sorted by: ..."
     * @param type    Dùng để in "Sort type: ASC/DESC"
     */
    public void printUninsuredCarsReport(List<Car> sorted,
                                     CarSorterField field,
                                     SorterType type) {

        // ── Header ────────────────────────────────────────────────────────
        System.out.println();
        System.out.println("Report    : UNINSURED CARS");
        System.out.println();
        System.out.println("Sorted by : " + toDisplayName(field));
        System.out.println("Sort type : " + type.name());
        System.out.println();

        System.out.println(CAR_SEP);
        System.out.printf(CAR_FMT,
                "No.", "License Plate", "Registration Date",
                "Vehicle Owner", "Brand", "Vehicle Type", "Value");
        System.out.println(CAR_SEP);

        // ── Rows ──────────────────────────────────────────────────────────
        if (sorted.isEmpty()) {
            System.out.println("  [No uninsured cars found]");
        } else {
            for (int i = 0; i < sorted.size(); i++) {
                Car car = sorted.get(i);
                System.out.printf(CAR_FMT,
                        i + 1,
                        car.getLicensePlate(),
                        car.getRegistrationDate().format(DISPLAY_DATE),
                        car.getCarOwner(),
                        car.getCarBrand(),
                        car.getVehicleType() + " seats",
                        formatCurrency(car.getVehicleValue()));
            }
        }

        System.out.println(CAR_SEP);
        System.out.println();
    }

    // ── Function 2, 3: Single Car Info ───────────────────────────────────────
    /*Method này không thay đổi gì — nó đã đúng SRP từ đầu: nhận Car → print.*/
    public void printCarInfo(Car car) {
        System.out.println();
        System.out.println("  =================================================");
        System.out.println("    CAR INFORMATION");
        System.out.println("  =================================================");
        System.out.printf ("    License Plate     : %s%n", car.getLicensePlate());
        System.out.printf ("    Car Owner         : %s%n", car.getCarOwner());
        System.out.printf ("    Brand             : %s%n", car.getCarBrand());
        System.out.printf ("    Vehicle Type      : %d seats%n", car.getVehicleType());
        System.out.printf ("    Vehicle Value     : %s%n", formatCurrency(car.getVehicleValue()));
        System.out.printf ("    Registration Date : %s%n",
                car.getRegistrationDate().format(DISPLAY_DATE));
        System.out.printf ("    Registration Place: %s%n", car.getRegistrationPlace());
        System.out.println("  =================================================");
        System.out.println();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    
    //Định dạng mệnh giá tiền của fee, và vehicleValue.
    private String formatCurrency(double amount) {
        return String.format(DISPLAY_LOCALE, "$ %,.0f", amount);
    }

    /*Hai method toDisplayName() được dùng để in loại Sorted by:*/
    private String toDisplayName(InsuranceSorterField field) {
        switch (field) {
            case INSURANCE_ID:    return "Insurance Id";
            case ESTABLISHED_DATE: return "Established Date";
            case LICENSE_PLATE:   return "License Plate";
            case CUSTOMER_NAME:   return "Customer Name";
            case PERIOD:          return "Insurance Period";
            case FEE:             return "Insurance Fee";
            default:              return field.name();
        }
    }

    private String toDisplayName(CarSorterField field) {
        switch (field) {
            case LICENSE_PLATE:      return "License Plate";
            case CAR_OWNER:          return "Vehicle Owner";
            case REGISTRATION_DATE:  return "Registration Date";
            case VEHICLE_VALUE:      return "Vehicle Value";
            case VEHICLE_TYPE:       return "Vehicle Type";
            default:                 return field.name();
        }
    }
}