package com.poly.lumina.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.poly.lumina.service.OrderService;
import com.poly.lumina.entity.Order;
import com.poly.lumina.entity.OrderDetail;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminOrderController {
    @Autowired
    private OrderService orderService;

    @GetMapping("/orders")
    public String orders(@RequestParam(value = "keyword", required = false) String keyword,
                         @RequestParam(value = "filterDate", required = false) String filterDate,
                         @RequestParam(value = "status", required = false) String status,
                         @RequestParam(value = "page", defaultValue = "0") int page,
                         Model model) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orderPage = orderService.getOrdersAdmin(keyword, filterDate, status, pageable);
        
        model.addAttribute("ordersPage", orderPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("filterDate", filterDate);
        model.addAttribute("status", status);
        
        return "page/admin/orders";
    }

    @GetMapping("/order-form/{id}")
    public String orderForm(@PathVariable("id") Long id, Model model) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            return "redirect:/admin/orders";
        }
        List<OrderDetail> orderDetails = orderService.getOrderDetailsByOrderId(id);
        
        model.addAttribute("order", order);
        model.addAttribute("orderDetails", orderDetails);
        
        return "page/admin/order-form";
    }
    
    @PostMapping("/order/{id}/update-status")
    public String updateOrderStatus(@PathVariable("id") Long id, 
                                    @RequestParam("status") String status, 
                                    @RequestParam(value = "cancelReason", required = false) String cancelReason,
                                    RedirectAttributes redirectAttributes) {
        boolean success = orderService.updateOrderStatusAdmin(id, status, cancelReason);
        if (success) {
            redirectAttributes.addFlashAttribute("successMsg", "Cập nhật trạng thái thành công!");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Không thể cập nhật trạng thái đơn hàng này.");
        }
        return "redirect:/admin/order-form/" + id;
    }
}
