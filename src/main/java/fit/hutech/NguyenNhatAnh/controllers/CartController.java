package fit.hutech.NguyenNhatAnh.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

import fit.hutech.NguyenNhatAnh.entities.Book;
import fit.hutech.NguyenNhatAnh.services.BookService;
import fit.hutech.NguyenNhatAnh.services.CartService;
import fit.hutech.NguyenNhatAnh.services.OrderService;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;
    
    @Autowired
    private BookService bookService;

    @GetMapping
    public String showCart(Model model) {
        model.addAttribute("items", cartService.getItems());
        model.addAttribute("total", cartService.getTotalAmount());
        return "cart/index";
    }

    @GetMapping("/add/{id}")
    public String addToCart(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        if (book != null) {
            cartService.addToCart(book.getId(), book.getTitle(), book.getImage(), book.getPrice());
        }
        return "redirect:/cart";
    }

    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id) {
        cartService.removeFromCart(id);
        return "redirect:/cart";
    }

    @GetMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/cart";
    }

    // Import thÃªm OrderService
    @Autowired
    private OrderService orderService;

    @GetMapping("/checkout")
    public String checkoutForm(Model model) {
        if (cartService.getItems().isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("items", cartService.getItems());
        model.addAttribute("total", cartService.getTotalAmount());
        return "cart/checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam String customerName,
                           @RequestParam String shippingAddress,
                           @RequestParam String phoneNumber,
                           @RequestParam String email,
                           @RequestParam(required = false) String note,
                           @RequestParam(defaultValue = "COD") String paymentMethod,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {
        String username = null;
        if (principal != null) {
            username = principal.getName();
        }
        try {
            fit.hutech.NguyenNhatAnh.entities.Order order = orderService.createOrder(customerName, shippingAddress, phoneNumber, email, note, paymentMethod, username);
            redirectAttributes.addFlashAttribute("orderId", order.getId());
            redirectAttributes.addFlashAttribute("totalAmount", order.getTotalAmount());
            redirectAttributes.addFlashAttribute("paymentMethod", order.getPaymentMethod());
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart/checkout";
        }
        return "redirect:/cart/success";
    }
    
    @GetMapping("/success")
    public String success(@RequestParam(required = false) Long orderId, Model model) {
        if (orderId != null) {
            model.addAttribute("orderId", orderId);
            fit.hutech.NguyenNhatAnh.entities.Order order = orderService.getOrderById(orderId);
            if (order != null) {
                model.addAttribute("totalAmount", order.getTotalAmount());
                model.addAttribute("paymentMethod", order.getPaymentMethod());
            }
        }
        return "cart/success";
    }
}
