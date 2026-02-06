package fit.hutech.NguyenNhatAnh.controllers;

import fit.hutech.NguyenNhatAnh.dtos.SepayWebhookDto;
import fit.hutech.NguyenNhatAnh.entities.Order;
import fit.hutech.NguyenNhatAnh.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    // Helper method Ä‘á»ƒ trÃ­ch xuáº¥t sá»‘ tá»« chuá»—i
    private Long extractOrderId(String content) {
        if (content == null) return null;
        
        // Æ¯u tiÃªn tÃ¬m pattern "don hang <sá»‘>" hoáº·c "DH<sá»‘>"
        // Case insensitive
        Pattern specificPattern = Pattern.compile("(?:don\\s*hang|dh)\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher specificMatcher = specificPattern.matcher(content);
        if (specificMatcher.find()) {
            try {
                return Long.parseLong(specificMatcher.group(1));
            } catch (NumberFormatException e) {
                // Ignore
            }
        }

        // Fallback: TÃ¬m sá»‘ nguyÃªn cuá»‘i cÃ¹ng trong chuá»—i náº¿u khÃ´ng khá»›p pattern cá»¥ thá»ƒ
        Pattern pattern = Pattern.compile("\\d+");
        Matcher matcher = pattern.matcher(content);
        
        Long foundId = null;
        while (matcher.find()) {
            try {
                foundId = Long.parseLong(matcher.group());
            } catch (NumberFormatException e) {
                // Ignore very long numbers
            }
        }
        return foundId;
    }
}

