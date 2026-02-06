package fit.hutech.NguyenNhatAnh.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    private Long bookId;
    private String bookName;
    private String image;
    private Double price;
    private int quantity;
}
