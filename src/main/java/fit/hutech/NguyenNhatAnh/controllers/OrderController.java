package fit.hutech.NguyenNhatAnh.controllers;

import fit.hutech.NguyenNhatAnh.entities.Order;
import fit.hutech.NguyenNhatAnh.entities.User;
import fit.hutech.NguyenNhatAnh.services.OrderService;
import fit.hutech.NguyenNhatAnh.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private UserService userService;

    @GetMapping("")
    public String listOrders(Model model, Authentication authentication) {
        List<Order> orders;
        
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ADMIN"));
        
        if (isAdmin) {
            orders = orderService.getAllOrders();
        } else {
            String username = authentication.getName();
            orders = orderService.getOrdersByUser(username);
        }
        
        model.addAttribute("orders", orders);
        return "order/list";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Model model, Authentication authentication) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            return "redirect:/orders";
        }
        
        // Security check: Allow if Admin OR if order email matches user email
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ADMIN"));
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElse(null);
        
        if (!isAdmin) {
             if (user == null) {
                 return "redirect:/orders";
             }
             boolean isOwner = (order.getUser() != null && order.getUser().getId().equals(user.getId()))
                            || user.getEmail().equals(order.getEmail());
             
             if (!isOwner) {
                 return "redirect:/orders"; // Deny access
             }
        }
        
        model.addAttribute("order", order);
        return "order/detail";
    }

    @PostMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ADMIN"));
        if (isAdmin) {
            orderService.deleteOrder(id);
        }
        return "redirect:/orders";
    }

    @PostMapping("/confirm-payment/{id}")
    @ResponseBody
    public String confirmPayment(@PathVariable Long id) {
        orderService.updateOrderStatus(id, "PAID");
        return "success";
    }

    @GetMapping("/status/{id}")
    @ResponseBody
    public String checkStatus(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return order != null ? order.getStatus() : "NOT_FOUND";
    }

    @GetMapping("/simulation")
    public String simulationPage(Model model) {
        List<Order> pendingOrders = orderService.getPendingOrders();
        model.addAttribute("orders", pendingOrders);
        return "order/simulation";
    }
}

