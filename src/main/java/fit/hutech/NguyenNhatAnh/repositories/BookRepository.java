package fit.hutech.NguyenNhatAnh.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fit.hutech.NguyenNhatAnh.entities.Book;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    // TÃ¬m kiáº¿m theo tÃªn sÃ¡ch HOáº¶C tÃªn tÃ¡c giáº£ (chá»©a tá»« khÃ³a, khÃ´ng phÃ¢n biá»‡t hoa thÆ°á»ng)
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);

    // TÃ¬m kiáº¿m theo Category ID
    List<Book> findByCategoryId(Long categoryId);
}
