package fit.hutech.NguyenNhatAnh.controllers;

import fit.hutech.NguyenNhatAnh.entities.Order;
import fit.hutech.NguyenNhatAnh.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping({"", "/"})
    public String list(Model model) {
        List<Order> orders = orderService.getAllOrders();
        model.addAttribute("orders", orders);
        return "admin/order-list";
    }

    @GetMapping("/approve/{id}")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đơn hàng không tồn tại hoặc đã bị xoá.");
            return "redirect:/admin/orders";
        }

        String status = order.getStatus();
        if ("PAID".equals(status)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đơn hàng #" + id + " đã được thanh toán, không cần xác nhận lại.");
            return "redirect:/admin/orders";
        }
        if ("CANCELLED".equals(status)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xác nhận đơn hàng #" + id + " vì đã bị huỷ.");
            return "redirect:/admin/orders";
        }

        orderService.updateOrderStatus(id, "PAID");
        redirectAttributes.addFlashAttribute("successMessage", "Đã xác nhận đơn hàng #" + id + " thành công.");
        return "redirect:/admin/orders";
    }

    @GetMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đơn hàng không tồn tại hoặc đã bị xoá.");
            return "redirect:/admin/orders";
        }

        String status = order.getStatus();
        if ("CANCELLED".equals(status)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đơn hàng #" + id + " đã được huỷ trước đó.");
            return "redirect:/admin/orders";
        }
        if ("PAID".equals(status)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể huỷ đơn hàng #" + id + " vì đã thanh toán.");
            return "redirect:/admin/orders";
        }

        orderService.updateOrderStatus(id, "CANCELLED");
        redirectAttributes.addFlashAttribute("successMessage", "Đã huỷ đơn hàng #" + id + " thành công.");
        return "redirect:/admin/orders";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đơn hàng không tồn tại hoặc đã bị xoá.");
            return "redirect:/admin/orders";
        }

        String status = order.getStatus();
        if ("PAID".equals(status)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xoá đơn hàng #" + id + " vì đã thanh toán.");
            return "redirect:/admin/orders";
        }

        orderService.deleteOrder(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xoá đơn hàng #" + id + " thành công.");
        return "redirect:/admin/orders";
    }
}
