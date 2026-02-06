package fit.hutech.NguyenNhatAnh.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
@Entity
@Table(name = "orders") // "order" lÃ  tá»« khÃ³a cá»§a SQL nÃªn Ä‘áº·t tÃªn báº£ng lÃ  "orders"
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date orderDate = new Date();
    private Double totalAmount;
    
    private String customerName;
    private String shippingAddress;
    private String phoneNumber;
    private String email;
    private String note;
    private String paymentMethod;
    private String status = "PENDING"; // PENDING, PAID, CANCELLED

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderDetail> orderDetails;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
