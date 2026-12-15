/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package tools.sorter;

import java.util.Comparator;

/**
 *
 * @author NGOC THONG
 */
public interface SorterField<T>{ 
    //Sử dụng Generics T cho enum Car và Insurance
    /*Mục đích: Giống như thông đạo cho hai Objects Car và Insurance sử dụng chung vậy.
    Thông thường ta thấy method này giống như getter/Setter í. Vậy vì sao lại làm giống với một method getter như thế?? 
    Mà không đặt các getter trong chính các enum luôn??
    Bởi vì Nêu làm thế thì tại RecordSorter class sẽ phải viết 2 hàm sort logic i chang nhau cho Car và Insurance.
    ===> Làm mất đi tính Resuable và Đa hình Polymorniphism
    
    Kết luân: SorterField<T> là một interface chìa khoá vậy. Nó giúp kết nối cho sort() của RecordSorter class
    mà không bị sai hay bug, kết nối trơn tru luôn, và cái việc điều phối dữ liệu của ai vs của ai là do anh SorterField này
    đảm nhận*/
    Comparator<T> getComparator();
}
