package fit.hutech.NguyenNhatAnh.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import fit.hutech.NguyenNhatAnh.services.CartService;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private CartService cartService;

    @ModelAttribute("cartSize")
    public int getCartSize() {
        return cartService.getCartSize();
    }
}

