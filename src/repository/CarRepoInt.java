/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package repository;

/**
 *
 * @author NGOC THONG
 */
import models.Car;
public interface CarRepoInt extends RepoInt<String, Car>{
    /*Ở đây ta có thể khai báo bất kì methods khác mà ta muốn.
    Ví dụ như ta khai báo các method đặc trung của Car mà Insurance không có.
    
    Mục đích: 
    Có thể khai báo như một biến ở các class khác ==> DIP ==> Loosely Couply ==> Tang Service chỉ phụ thuộc vào CarRepo
    Có thể mở rộng hơn nếu muốn.
  
    */
}
