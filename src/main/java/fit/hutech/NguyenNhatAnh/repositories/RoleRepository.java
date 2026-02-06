package fit.hutech.NguyenNhatAnh.repositories;
import org.springframework.data.jpa.repository.JpaRepository;

import fit.hutech.NguyenNhatAnh.entities.Role;
public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByName(String name);
}   
