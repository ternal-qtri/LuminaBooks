package com.poly.lumina.controller.admin;

import com.poly.lumina.entity.Order;
import com.poly.lumina.entity.OrderStatus;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String filterDate,
                       @RequestParam(required = false) OrderStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("ordersPage", orderService.searchForAdmin(keyword, filterDate, status,
                PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "createdAt"))));
        model.addAttribute("keyword", keyword);
        model.addAttribute("filterDate", filterDate);
        model.addAttribute("status", status == null ? null : status.name());
        return "page/admin/orders";
    }

    @GetMapping("/order-form/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Order order = orderService.getById(id);
        model.addAttribute("order", order);
        model.addAttribute("orderDetails", order.getDetails());
        return "page/admin/order-form";
    }

    @PostMapping("/order/{id}/update-status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam OrderStatus status,
                               @RequestParam(required = false) String cancelReason,
                               RedirectAttributes ra) {
        try {
            orderService.updateStatusByAdmin(id, status, cancelReason);
            ra.addFlashAttribute("successMsg", "Cập nhật trạng thái thành công!");
        } catch (BusinessException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/order-form/" + id;
    }
}
