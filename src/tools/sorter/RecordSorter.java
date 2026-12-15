/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package tools.sorter;
import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;
import models.*;
/**
 *
 * @author NGOC THONG
 */
public class RecordSorter {
    /*Ở đây là ta làm hai functionality chính, cho Function 6 và 7.
    Sorting for insuranced cars (6) and uninsuranced cars (7)
    Ở đây, ta nên dùng Comparator đẻ so sánh điều này sẽ hiệu quả và ngắn gọn hơn.
    Yeah Maybe thế.*/
    public <T> List<T> sort(List<T> list, SorterField<T> field, SorterType type){
        //Bước 1: Khai báo biến Comparator<T> để lấy getComparator() từ dữ liệu. Kiểu vậy.
        Comparator<T> comparator = field.getComparator();
         
        //Bước 2: Check xem nó có là DESC KHÔNG. 
        if (type == SorterType.DESC){
            comparator = comparator.reversed();
        }
        
        //Bước cuối: Tạo result, cho hàm sort result đó theo khuôn của comparator.
        List<T> result = new ArrayList<>(list);
        result.sort(comparator);
        return result;
    }
    /*Logic ta sẽ dùng cho bài RecordSorter:
    Vấn đề: Khi viết sorter cho các methods của hai Objects thì ta sẽ viết ra nhiều mà logic của chúng thì hoàn toàn 
    giống nhau. Ví dụ như mỗi Objects ta cần sorter cho 4 attributes với 4 return type khác nhau cho 2 dạng sorters khác nhau
    Như vậy thì mỗi Objects sẽ có 8 methods sorter x 2 Objects = 16 methods cho sorter ==> Tình trạng High Coupling, Low Rehensive
    
    Solution: 
    Thay vì ta viết các method sort cho các attributes cho 2 Objects Car và Insurance thì ta cần rút ngắn hơn.
    Ta dùng Generics + Comparator Interface cho hai Objects ==> Vừa viết ít hơn mà đảm bào được tính Low Coupling, High Rehensive*/
}
