/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package validator;

/**
 *
 * @author NGOC THONG
 */
public interface Validator<T> {
    // Regex biển số xe (Ví dụ: 50H3-123.45, 51H1-888.88)
    String LICENSE_PLATE_REGEX = "^\\d{2}[a-zA-Z]\\d{1,2}-\\d{3}\\.\\d{2}$";
    /**Dựa theo file requirment.md thì không có yêu cầu cụ thể cho việc quy định biển số xe.
     * Nhưng dựa theo mẫu trình bày của Function 6 - 7, Nó sẽ thuộc kiểu biển số xe Việt Nam.
     * Cấu trúc: /Số tỉnh thành/ + chữ cái + /1 số/ + "-" + /2-3 số/ . /2 số/
    */
    
    // Regex tên chủ xe / khách hàng (chữ cái và khoảng trắng, từ 2 đến 35 ký tự)
    String OWNER_NAME_REGEX = "^[\\p{L}\\p{M}\\s]{2,35}$";
    
    // Regex mã bảo hiểm (từ 4 đến 10 ký tự chữ hoặc số)
    String INSURANCE_ID_REGEX = "^[a-zA-Z0-9]{4,10}$";
    
    // Định dạng ngày tháng
    String DATE_FORMAT_PATTERN = "dd/MM/uuuu"; 
    //Cái này sẽ được dùng cho phần nhập InterHelper cho nhập dữ liệu.

    // Phương thức kiểm tra tính hợp lệ của đối tượng
    void validate(T data, boolean isUpdate) throws ValidationException;
}
