package fit.hutech.NguyenNhatAnh.controllers;

import fit.hutech.NguyenNhatAnh.dtos.SepayWebhookDto;
import fit.hutech.NguyenNhatAnh.entities.Order;
import fit.hutech.NguyenNhatAnh.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentWebhookController.class);
    private final OrderService orderService;

    @PostMapping("/sepay-webhook")
    public ResponseEntity<String> handleSepayWebhook(@RequestBody SepayWebhookDto payload) {
        logger.info("Received Webhook: {}", payload);

        // 1. Kiá»ƒm tra transaction
        if (!"in".equals(payload.getTransferType())) {
            return ResponseEntity.ok("Ignored: Not an incoming transfer");
        }

        // 2. PhÃ¢n tÃ­ch ná»™i dung Ä‘á»ƒ láº¥y Order ID
        // Giáº£ sá»­ ná»™i dung lÃ  "Thanh toan don hang 123" hoáº·c "DH123"
        String content = payload.getContent();
        Long orderId = extractOrderId(content);

        if (orderId == null) {
            logger.warn("Could not extract Order ID from content: {}", content);
            return ResponseEntity.ok("Ignored: No Order ID found");
        }

        // 3. TÃ¬m Ä‘Æ¡n hÃ ng
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            logger.warn("Order not found with ID: {}", orderId);
            return ResponseEntity.ok("Ignored: Order not found");
        }

        // 4. Kiá»ƒm tra sá»‘ tiá»n (Optional: cho phÃ©p sai sá»‘ nhá» hoáº·c yÃªu cáº§u chÃ­nh xÃ¡c)
        if (payload.getTransferAmount() < order.getTotalAmount()) {
             logger.warn("Insufficient amount. Received: {}, Expected: {}", payload.getTransferAmount(), order.getTotalAmount());
             // CÃ³ thá»ƒ update status lÃ  "PARTIAL_PAYMENT" náº¿u muá»‘n
             return ResponseEntity.ok("Ignored: Insufficient amount");
        }

        // 5. Cáº­p nháº­t tráº¡ng thÃ¡i
        if (!"PAID".equals(order.getStatus())) {
            orderService.updateOrderStatus(orderId, "PAID");
            logger.info("Order {} updated to PAID", orderId);
        }

        return ResponseEntity.ok("Success");
    }

    // Helper method để trích xuất Order ID từ nội dung chuyển khoản
    private Long extractOrderId(String content) {
        if (content == null || content.trim().isEmpty()) return null;
        
        // 1. Tìm pattern "don hang <số>" hoặc "dh<số>" hoặc "order <số>"
        Pattern specificPattern = Pattern.compile("(?:don\\s*hang|dh|order)\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher specificMatcher = specificPattern.matcher(content);
        if (specificMatcher.find()) {
            try {
                return Long.parseLong(specificMatcher.group(1));
            } catch (NumberFormatException e) {
                // Ignore
            }
        }

        // 2. Nếu không tìm thấy pattern cụ thể, thử tìm các số trong chuỗi
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(content);
        
        List<Long> potentialIds = new ArrayList<>();
        while (matcher.find()) {
            try {
                potentialIds.add(Long.parseLong(matcher.group()));
            } catch (NumberFormatException e) {
                // Ignore very long numbers
            }
        }

        // Nếu chỉ có duy nhất một số, đó có thể là Order ID
        if (potentialIds.size() == 1) {
            return potentialIds.get(0);
        }

        // Nếu có nhiều số và không có prefix, chúng ta không thể chắc chắn
        return null;
    }
}

