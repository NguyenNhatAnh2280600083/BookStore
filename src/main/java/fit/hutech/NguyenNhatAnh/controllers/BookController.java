package fit.hutech.NguyenNhatAnh.controllers;

import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fit.hutech.NguyenNhatAnh.entities.Book;
import fit.hutech.NguyenNhatAnh.services.BookService;
import fit.hutech.NguyenNhatAnh.services.CategoryService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/book")
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    @Autowired
    public BookController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    // --- Sá»¬A HÃ€M INDEX Äá»‚ TÃŒM KIáº¾M VÃ€ Lá»ŒC THEO CATEGORY ---
    @GetMapping
    public String index(@RequestParam(value = "keyword", required = false) String keyword, 
                        @RequestParam(value = "categoryId", required = false) Long categoryId,
                        Model model) {
        List<Book> books;
        
        if (keyword != null && !keyword.isEmpty()) {
            books = bookService.searchBooks(keyword);
        } else if (categoryId != null) {
            books = bookService.getBooksByCategoryId(categoryId);
        } else {
            books = bookService.getAllBooks();
        }
        
        model.addAttribute("books", books);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("book") Book book,
                         BindingResult result,
                         @RequestParam(value = "categoryId", required = false) Long categoryId,
                         @RequestParam("imageFile") MultipartFile imageFile,
                         Model model) {

        if (categoryId == null || categoryId == -1) {
            result.rejectValue("category", "error.category", "Category is required");
        }

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/create";
        }

        if (!imageFile.isEmpty()) {
            try {
                String fileName = imageFile.getOriginalFilename();
                // Save to src/main/resources/static/images
                Path path = Paths.get("src/main/resources/static/images/" + fileName);
                Files.createDirectories(path.getParent());
                Files.write(path, imageFile.getBytes());
                
                // Save to target/classes/static/images
                Path targetPath = Paths.get("target/classes/static/images/" + fileName);
                Files.createDirectories(targetPath.getParent());
                Files.write(targetPath, imageFile.getBytes());

                book.setImage(fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        book.setCategory(categoryService.getCategoryById(categoryId));
        bookService.addBook(book);
        return "redirect:/book";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return "redirect:/book";
        }
        model.addAttribute("book", book);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "book/edit";
    }

    @PostMapping("/edit")
    public String edit(@Valid @ModelAttribute("book") Book book,
                       BindingResult result,
                       @RequestParam(value = "categoryId", required = false) Long categoryId,
                       @RequestParam("imageFile") MultipartFile imageFile,
                       Model model) {

        if (categoryId == null || categoryId == -1) {
            result.rejectValue("category", "error.category", "Category is required");
        }

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "book/edit";
        }

        Book existingBook = bookService.getBookById(book.getId());

        if (!imageFile.isEmpty()) {
            try {
                String fileName = imageFile.getOriginalFilename();
                // Save to src/main/resources/static/images
                Path path = Paths.get("src/main/resources/static/images/" + fileName);
                Files.createDirectories(path.getParent());
                Files.write(path, imageFile.getBytes());
                
                // Save to target/classes/static/images
                Path targetPath = Paths.get("target/classes/static/images/" + fileName);
                Files.createDirectories(targetPath.getParent());
                Files.write(targetPath, imageFile.getBytes());

                book.setImage(fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            if (existingBook != null) {
                book.setImage(existingBook.getImage());
            }
        }

        book.setCategory(categoryService.getCategoryById(categoryId));
        bookService.updateBook(book);
        return "redirect:/book";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa sách thành công!");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa sách này vì đã có trong đơn hàng hoặc dữ liệu khác!");
        }
        return "redirect:/book";
    }

    // ÄÆ°á»ng dáº«n test bÃ i 8
    @GetMapping("/api-test") 
    public String showApiPage() {
        return "book/list_api";
    }
}
