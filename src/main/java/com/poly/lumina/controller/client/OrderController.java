package com.poly.lumina.controller.client;

import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.security.CustomUserDetails;
import com.poly.lumina.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/my-orders")
    public String myOrders(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("orders", orderService.getOrdersOfUser(principal.getId()));
        return "page/client/my-orders";
    }

    @GetMapping("/order-detail/{id}")
    public String orderDetail(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("order", orderService.getOrderOfUser(id, principal.getId()));
        return "page/client/order-detail";
    }

    @PostMapping("/order/cancel/{id}")
    public String cancelOrder(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails principal,
                              RedirectAttributes ra) {
        try {
            orderService.cancelByCustomer(id, principal.getId());
            ra.addFlashAttribute("success", "Đã hủy đơn hàng thành công");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/my-orders";
    }

    @GetMapping("/order-success")
    public String orderSuccess(@RequestParam(required = false) Long orderId, Model model) {
        model.addAttribute("orderId", orderId);
        return "page/client/order-success";
    }
}
