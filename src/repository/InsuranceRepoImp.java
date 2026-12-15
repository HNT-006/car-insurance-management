/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repository;

/**
 *
 * @author NGOC THONG
 */
import models.Insurance;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class InsuranceRepoImp implements InsuranceRepoInt {

    private Map<String, Insurance> list = new HashMap<>();

    private String normalize(String key) {
        return key.toUpperCase();
    }

    @Override
    public void add(Insurance ins) {
        list.put(ins.getInsuranceId().toUpperCase(), ins);
    }

    @Override
    public void delete(String insuranceId) {
        list.remove(normalize(insuranceId));
    }

    @Override
    public void update(String insuranceId, Insurance ins) {
        list.put(normalize(insuranceId), ins);
    }

    @Override
    public Insurance find(String insuranceId) {
        return list.get(normalize(insuranceId));
    }

    @Override
    public List<Insurance> display() {
        return new ArrayList<>(list.values());
    }

    /*Method exists(String insuranceId) sẽ kiểm tra tính độc nhất của Insurance khi muốn THÊM một đối tượng mới vào
    ==> Methods được dùng chủ yếu bởi insuranceValidator để kiểm tra tính độc nhất.*/
    @Override
    public boolean exists(String insuranceId) {
        if (insuranceId == null) {
            return false;
        }
        for (Insurance ins : list.values()) {
            if (ins.getInsuranceId().equalsIgnoreCase(insuranceId)) {
                return true;
            }
        }
        return false;
    }

    /*Method existByLicensePlate:
    1. Function 4: Delete a Car. 
    Ta không thể xoá một Car khi nó đang cơ bảo hiểm. 
    ==> Nếu gọi insuranceRepo.existByLicensePlate(String licensePlate) mà trả về True thì ta không xoá xe
    
    2. Function 7: Report uninsured Car.
    Chương trình yêu cầu xuất các xe KHÔNG XUẤT HIỆN TRONG DANH SÁCH HỢP ĐỒNG BẢO HIỂM  
    
    ==> TÓM LẠI : LicensePlate == Foreign Key - liên thông giữa hai chương trình.*/
    @Override
    public boolean existByLicensePlate(String licensePlate) {
        if (licensePlate == null || licensePlate.isEmpty()) {
            return false;
        }

        for (Insurance ins : list.values()) {
            if (ins.getLicensePlate().equalsIgnoreCase(licensePlate)) {
                //Ở đây tôi muốn so sánh mà không liên quan gì đến upper/lowwer case.
                //Ví dụ: 36A2-678.90 == 36a2-678.90
                return true;
            }
        }
        return false;
    }

        @Override
    public void replaceAll(Map<? extends String, ? extends Insurance> data) {
        list.clear();
        for (Insurance ins : data.values()) {
            add(ins);
        }
    }
}
