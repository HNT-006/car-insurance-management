/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package repository;

/**
 *
 * @author NGOC THONG
 */
import models.Car;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
public class CarRepoImp implements CarRepoInt{
    private Map<String, Car> list = new HashMap<>();
    
    private String normalize(String key){
        return key.toUpperCase();
    }
    @Override
    public void add(Car car){
        list.put(normalize(car.getLicensePlate()), car);
    }
    
    @Override
    public void delete(String key){
        list.remove(key.toUpperCase());
    }
    
    @Override 
    public void update(String key, Car car){
       list.put(key.toUpperCase(), car); 
       //Không cần check luôn, bởi Service đã check rồi chỉ cần gọi là oke.
    }
    
    @Override
    public Car find(String key){
        return list.get(key.toUpperCase());
    }
    @Override
    public List<Car> display(){
        return new ArrayList<>(list.values());
    }
    /*Method exists(String licensePlate) sẽ kiểm tra tính độc nhất của Car khi muốn THÊM một đối tượng mới vào
    ==> Methods được dùng chủ yếu bởi carValidator để kiểm tra tính độc nhất.*/
    @Override
    public boolean exists(String licensePlate){
        if (licensePlate == null){
            return false;
        }
        
        return list.containsKey(licensePlate.toUpperCase());
    }
    
        @Override
    public void replaceAll(Map<? extends String, ? extends Car> data) {
        list.clear();
        for (Car car : data.values()) {
            add(car);
        }
    }
}