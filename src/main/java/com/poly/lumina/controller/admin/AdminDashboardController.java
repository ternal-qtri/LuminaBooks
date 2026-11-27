package com.poly.lumina.controller.admin;

import com.poly.lumina.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalRevenue", dashboardService.getRevenueThisMonth());
        model.addAttribute("revenueGrowth", dashboardService.getRevenueGrowth());
        model.addAttribute("totalOrders", dashboardService.getOrdersThisMonth());
        model.addAttribute("ordersGrowth", dashboardService.getOrdersGrowth());
        model.addAttribute("totalCustomers", dashboardService.getTotalCustomers());
        model.addAttribute("totalBooks", dashboardService.getTotalBooks());
        model.addAttribute("revenueLast6Months", dashboardService.getRevenueLast6Months());
        model.addAttribute("revenueByCategory", dashboardService.getRevenueByCategoryThisMonth());
        model.addAttribute("todayOrders", dashboardService.getTodayOrders());
        return "page/admin/dashboard";
    }
}
