package com.poly.lumina.controller.client;

import com.poly.lumina.service.ShoppingCartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Đưa số lượng sách trong giỏ vào mọi trang để hiển thị trên header. */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalControllerAdvice {

    private final ShoppingCartService cartService;

    @ModelAttribute("cartCount")
    public int cartCount() {
        return cartService.getCount();
    }
}
