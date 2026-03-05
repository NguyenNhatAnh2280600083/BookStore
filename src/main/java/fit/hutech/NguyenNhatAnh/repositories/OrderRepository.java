package fit.hutech.NguyenNhatAnh.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fit.hutech.NguyenNhatAnh.entities.Order;
import fit.hutech.NguyenNhatAnh.entities.User;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByEmail(String email);
    List<Order> findByUser(User user);
    List<Order> findByStatus(String status);
    List<Order> findAllByOrderByOrderDateDesc();
}
