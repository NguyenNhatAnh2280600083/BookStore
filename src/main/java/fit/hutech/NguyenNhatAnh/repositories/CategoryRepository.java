package fit.hutech.NguyenNhatAnh.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fit.hutech.NguyenNhatAnh.entities.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
