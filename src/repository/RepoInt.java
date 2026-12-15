/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package repository;

/**
 *
 * @author NGOC THONG
 */
import java.util.List;
import java.util.Map;
public interface RepoInt<K, T>{ //KHAI BÁO DÀNH RIÊNG KHI DÙNG HASH_MAP VỚI KEY = K, VALUE = T
    void add(T item);
    void delete(K key);
    void update(K key, T item);
    
    T find(K key); //Trả về một item của đối tượng khi tìm thấy, ngược lại trả về null.
    List<T> display();
    
    boolean exists(K uniqueAttributes); 
    //Khác với find(), kiểm tra theo unique attributes có trong Object.
    /*
    Trong trường hợp này, hai unique cần check là insuranceId (Insurance) và licensePlate (Car)*/
    
    /*Sử dụng kĩ thuật Willcard cho phần này.*/
    void replaceAll(Map<? extends K,? extends T> data); 
}
