package com.poly.lumina.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.poly.lumina.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalRevenue", dashboardService.getTotalRevenueCurrentMonth());
        model.addAttribute("revenueGrowth", dashboardService.getRevenueGrowth());
        model.addAttribute("totalOrders", dashboardService.getTotalOrdersCurrentMonth());
        model.addAttribute("ordersGrowth", dashboardService.getOrdersGrowth());
        
        model.addAttribute("totalCustomers", dashboardService.getTotalCustomers());
        model.addAttribute("totalBooks", dashboardService.getTotalBooks());
        model.addAttribute("revenueLast6Months", dashboardService.getRevenueLast6Months());
        model.addAttribute("revenueByCategory", dashboardService.getRevenueByCategoryCurrentMonth());
        model.addAttribute("todayOrders", dashboardService.getTodayOrders());
        
        return "page/admin/dashboard";
    }
}
