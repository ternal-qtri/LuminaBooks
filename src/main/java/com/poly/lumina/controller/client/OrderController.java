package com.poly.lumina.controller.client;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.beans.factory.annotation.Autowired;

@Controller
public class OrderController {

    @Autowired
    private com.poly.lumina.repository.OrderRepository orderRepository;

    @Autowired
    private com.poly.lumina.service.OrderService orderService;

    @GetMapping("/my-orders")
    public String myOrders(org.springframework.ui.Model model, org.springframework.security.core.Authentication authentication) {
        if (authentication != null) {
            String username = authentication.getName();
            model.addAttribute("orders", orderRepository.findByUser_UsernameOrderByCreatedAtDesc(username));
        }
        return "page/client/my-orders";
    }

    @PostMapping("/order/cancel/{id}")
    public String cancelOrder(@PathVariable("id") Long id, org.springframework.security.core.Authentication authentication, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        if (authentication != null) {
            boolean success = orderService.cancelOrder(id, authentication.getName());
            if (success) {
                redirectAttributes.addFlashAttribute("success", "Đã hủy đơn hàng thành công");
            } else {
                redirectAttributes.addFlashAttribute("error", "Không thể hủy đơn hàng này");
            }
        }
        return "redirect:/my-orders";
    }

    @GetMapping("/order-detail/{id}")
    public String orderDetail(@PathVariable String id) {
        return "page/client/order-detail";
    }

    @GetMapping("/order-success")
    public String orderSuccess() {
        return "page/client/order-success";
    }
}
