/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tools.sorter;

import java.util.Comparator;
import models.Insurance;

/**
 *
 * @author NGOC THONG
 */
//    private String insuranceId; //HashMap ==> Key **
//    private LocalDate establishedDate; //Unique **
//    private String licensePlate; //FK **
//    private String customerName; **
//    private int period; // In {12, 24, 36}
//    private double fee;
public enum InsuranceSorterField implements SorterField<Insurance> {
    INSURANCE_ID(Comparator.comparing(Insurance::getInsuranceId, String.CASE_INSENSITIVE_ORDER)),
    LICENSE_PLATE(Comparator.comparing(Insurance::getLicensePlate, String.CASE_INSENSITIVE_ORDER)),
    CUSTOMER_NAME(Comparator.comparing(Insurance::getCustomerName, String.CASE_INSENSITIVE_ORDER)),
    ESTABLISHED_DATE(Comparator.comparing(Insurance::getEstablishedDate)),
    PERIOD(Comparator.comparingInt(Insurance::getPeriod)),
    FEE(Comparator.comparingDouble(Insurance::getFee));

    /*Đối với kiểu dữ liệu nguyên thuỷ, int và double, ta nên dùng comparingInt và comparingDouble
    Lý do: 
    Cơ chế: comparing() sẽ gọi Function<T, O> trong đó O là Object, để so sánh.
    Khi gọi getPeriod thì sẽ trả về int (primitive), Java cần chuyển sang Integer nữa ==> Mắc công với tốn tài nguyên thôi
    ===> Cho nên, gọi comparingInt là ngon luôn vì không cần chuyển primitive sang Object nữa*/
    private final Comparator<Insurance> comparator;

    private InsuranceSorterField(Comparator<Insurance> comparator) {
        this.comparator = comparator;
    }

    @Override
    public Comparator<Insurance> getComparator() {
        return comparator;
    }
}
