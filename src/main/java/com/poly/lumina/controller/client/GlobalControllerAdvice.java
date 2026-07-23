package com.poly.lumina.controller.client;

import com.poly.lumina.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {
    
    @Autowired
    private ShoppingCartService cartService;
    
    @ModelAttribute("cartCount")
    public int cartCount() {
        return cartService.getCount();
    }
}
