package fit.hutech.NguyenNhatAnh.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fit.hutech.NguyenNhatAnh.entities.Book;
import fit.hutech.NguyenNhatAnh.services.BookService;
import fit.hutech.NguyenNhatAnh.viewmodels.BookGetVm;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ApiController {
    
    private final BookService bookService;
    // ÄÃ£ xÃ³a dÃ²ng CategoryService thá»«a á»Ÿ Ä‘Ã¢y

    // 1. Láº¥y danh sÃ¡ch sÃ¡ch
    @GetMapping("/books")
    public ResponseEntity<List<BookGetVm>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks()
                .stream()
                .map(BookGetVm::from)
                .collect(Collectors.toList()));
    }

    // 2. Láº¥y chi tiáº¿t sÃ¡ch theo ID
    @GetMapping("/books/{id}")
    public ResponseEntity<BookGetVm> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(BookGetVm.from(book));
    }

    // 3. XÃ³a sÃ¡ch
    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBookById(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok().build();
    }
    
    // 4. TÃ¬m kiáº¿m sÃ¡ch
    @GetMapping("/books/search")
    public ResponseEntity<List<BookGetVm>> searchBooks(@RequestParam String keyword) {
        return ResponseEntity.ok(bookService.searchBooks(keyword)
                .stream()
                .map(BookGetVm::from)
                .collect(Collectors.toList()));
    }
}
