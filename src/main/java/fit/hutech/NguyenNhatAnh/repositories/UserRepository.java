package fit.hutech.NguyenNhatAnh.repositories;
import org.springframework.data.jpa.repository.JpaRepository;

import fit.hutech.NguyenNhatAnh.entities.User;
public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    User findByEmail(String email);
}
