package fit.hutech.NguyenNhatAnh.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fit.hutech.NguyenNhatAnh.entities.Book;
import fit.hutech.NguyenNhatAnh.entities.CartItem;
import fit.hutech.NguyenNhatAnh.entities.Order;
import fit.hutech.NguyenNhatAnh.entities.OrderDetail;
import fit.hutech.NguyenNhatAnh.entities.User;
import fit.hutech.NguyenNhatAnh.repositories.BookRepository;
import fit.hutech.NguyenNhatAnh.repositories.OrderRepository;
import fit.hutech.NguyenNhatAnh.repositories.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public Order createOrder(String customerName, String address, String phone, String email, String note, String paymentMethod, String username) {
        Order order = new Order();
        order.setCustomerName(customerName);
        order.setShippingAddress(address);
        order.setPhoneNumber(phone);
        order.setEmail(email);
        order.setNote(note);
        order.setPaymentMethod(paymentMethod);
        order.setTotalAmount(cartService.getTotalAmount());
        
        if (username != null) {
            User user = userRepository.findByUsername(username);
            order.setUser(user);
        }

        List<OrderDetail> orderDetails = new ArrayList<>();
        for (CartItem item : cartService.getItems()) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrder(order);
            
            // Láº¥y sÃ¡ch tá»« DB Ä‘á»ƒ kiá»ƒm tra tá»“n kho vÃ  cáº­p nháº­t
            Book book = bookRepository.findById(item.getBookId())
                    .orElseThrow(() -> new RuntimeException("Book not found"));
            
            if (book.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for book: " + book.getTitle());
            }
            
            // Trá»« tá»“n kho
            book.setQuantity(book.getQuantity() - item.getQuantity());
            bookRepository.save(book);
            
            orderDetail.setBook(book);
            orderDetail.setQuantity(item.getQuantity());
            orderDetail.setPrice(item.getPrice());
            orderDetails.add(orderDetail);
        }
        order.setOrderDetails(orderDetails);
        orderRepository.save(order);
        
        cartService.clearCart();
        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }
    
    public List<Order> getOrdersByEmail(String email) {
        return orderRepository.findByEmail(email);
    }
    
    public List<Order> getOrdersByUser(String username) {
        User user = userRepository.findByUsername(username);
        if (user != null) {
            return orderRepository.findByUser(user);
        }
        return new ArrayList<>();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            // Nếu đơn hàng chưa bị hủy và chưa thanh toán, hoàn trả tồn kho trước khi xóa
            if (!"CANCELLED".equalsIgnoreCase(order.getStatus()) && !"PAID".equalsIgnoreCase(order.getStatus())) {
                for (OrderDetail detail : order.getOrderDetails()) {
                    Book book = detail.getBook();
                    book.setQuantity(book.getQuantity() + detail.getQuantity());
                    bookRepository.save(book);
                }
            }
            orderRepository.delete(order);
        }
    }

    public void updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        
        // Nếu chuyển sang CANCELLED, hoàn trả tồn kho
        if ("CANCELLED".equalsIgnoreCase(status) && !"CANCELLED".equalsIgnoreCase(order.getStatus())) {
            for (OrderDetail detail : order.getOrderDetails()) {
                Book book = detail.getBook();
                book.setQuantity(book.getQuantity() + detail.getQuantity());
                bookRepository.save(book);
            }
        }
        
        order.setStatus(status);
        orderRepository.save(order);
    }

    public List<Order> getPendingOrders() {
        return orderRepository.findByStatus("PENDING");
    }
}

