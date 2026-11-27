package com.poly.lumina.controller.client;

import com.poly.lumina.dto.CartItem;
import com.poly.lumina.entity.Book;
import com.poly.lumina.entity.Order;
import com.poly.lumina.entity.User;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.security.CustomUserDetails;
import com.poly.lumina.service.BookService;
import com.poly.lumina.service.OrderService;
import com.poly.lumina.service.ShoppingCartService;
import com.poly.lumina.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final ShoppingCartService cartService;
    private final BookService bookService;
    private final UserService userService;
    private final OrderService orderService;

    @GetMapping
    public String cart(Model model) {
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getAmount());
        return "page/client/cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long bookId,
                      @RequestParam(defaultValue = "1") int quantity,
                      @RequestHeader(value = "Referer", required = false) String referer) {
        Book book = bookService.getActiveById(bookId);
        cartService.add(new CartItem(book.getId(), book.getTitle(), book.getImage(), book.getPrice(), quantity));
        return "redirect:" + backTo(referer);
    }

    @PostMapping("/update")
    public String update(@RequestParam Long bookId, @RequestParam int quantity) {
        cartService.update(bookId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{bookId}")
    public String remove(@PathVariable Long bookId) {
        cartService.remove(bookId);
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(@AuthenticationPrincipal CustomUserDetails principal, Model model, RedirectAttributes ra) {
        String error = checkoutError(principal);
        if (error != null) {
            ra.addFlashAttribute("error", error);
            return "redirect:/cart";
        }

        User user = userService.getById(principal.getId());
        model.addAttribute("fullname", user.getFullname());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("phone", user.getPhone());
        model.addAttribute("address", user.getAddress());
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalAmount", cartService.getAmount());
        return "page/client/checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@AuthenticationPrincipal CustomUserDetails principal,
                             @RequestParam String phone,
                             @RequestParam String address,
                             RedirectAttributes ra) {
        String error = checkoutError(principal);
        if (error != null) {
            ra.addFlashAttribute("error", error);
            return "redirect:/cart";
        }

        try {
            User user = userService.getById(principal.getId());
            Order order = orderService.placeOrder(user, phone, address, cartService.getItems());
            cartService.clear();
            return "redirect:/order-success?orderId=" + order.getId();
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    private String checkoutError(CustomUserDetails principal) {
        if (cartService.isEmpty()) return "Giỏ hàng đang trống";
        if (principal.isStaff()) return "Tài khoản quản trị không được phép mua hàng";
        return null;
    }

    /** Chỉ quay lại đường dẫn nội bộ (bỏ phần host) để tránh bị chuyển hướng sang trang lạ. */
    private String backTo(String referer) {
        if (referer == null) return "/cart";
        try {
            URI uri = URI.create(referer);
            String path = uri.getRawPath();
            if (path == null || !path.startsWith("/")) return "/cart";
            return uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException e) {
            return "/cart";
        }
    }
}
