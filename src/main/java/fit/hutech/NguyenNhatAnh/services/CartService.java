package fit.hutech.NguyenNhatAnh.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import fit.hutech.NguyenNhatAnh.entities.CartItem;

@Service
@SessionScope
public class CartService {
    private final List<CartItem> items = new ArrayList<>();

    // ThÃªm sÃ¡ch vÃ o giá»
    public void addToCart(Long bookId, String bookName, String image, Double price) {
        // Kiá»ƒm tra sÃ¡ch Ä‘Ã£ cÃ³ trong giá» chÆ°a
        for (CartItem item : items) {
            if (item.getBookId().equals(bookId)) {
                item.setQuantity(item.getQuantity() + 1); // CÃ³ rá»“i thÃ¬ tÄƒng sá»‘ lÆ°á»£ng
                return;
            }
        }
        // ChÆ°a cÃ³ thÃ¬ thÃªm má»›i
        items.add(new CartItem(bookId, bookName, image, price, 1));
    }

    // XÃ³a sÃ¡ch khá»i giá»
    public void removeFromCart(Long bookId) {
        items.removeIf(item -> item.getBookId().equals(bookId));
    }

    // XÃ³a sáº¡ch giá»
    public void clearCart() {
        items.clear();
    }

    // Láº¥y danh sÃ¡ch Ä‘á»ƒ hiá»ƒn thá»‹
    public List<CartItem> getItems() {
        return items;
    }
    
    // TÃ­nh tá»•ng tiá»n
    public double getTotalAmount() {
        return items.stream()
                    .mapToDouble(item -> item.getPrice() * item.getQuantity())
                    .sum();
    }

    // Láº¥y tá»•ng sá»‘ lÆ°á»£ng sáº£n pháº©m trong giá»
    public int getCartSize() {
        return items.stream()
                    .mapToInt(CartItem::getQuantity)
                    .sum();
    }
}
