/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package repository;

import models.Insurance;

/**
 *
 * @author NGOC THONG
 */
public interface InsuranceRepoInt extends RepoInt<String, Insurance>{
    
    boolean existByLicensePlate (String licensePlate);
     /*Ở đây ta có thể khai báo bất kì methods khác mà ta muốn.
    Ví dụ như ta khai báo các method đặc trung của Insurance ma Car  không có. 
    
    Mục đích: 
    Có thể khai báo như một biến ở các class khác ==> DIP ==> Loosely Couply ==> Tang Service chỉ phụ thuộc vào CarRepo
    Có thể mở rộng hơn nếu muốn.
  
    */
}
