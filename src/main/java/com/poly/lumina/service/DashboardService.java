package com.poly.lumina.service;

import com.poly.lumina.dto.RevenueByCategory;
import com.poly.lumina.dto.RevenueByMonth;
import com.poly.lumina.entity.Order;
import com.poly.lumina.entity.OrderStatus;
import com.poly.lumina.repository.BookRepository;
import com.poly.lumina.repository.OrderRepository;
import com.poly.lumina.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public BigDecimal getRevenueThisMonth() {
        return revenueOfMonth(firstDayOfThisMonth());
    }

    public double getRevenueGrowth() {
        LocalDate thisMonth = firstDayOfThisMonth();
        return growthPercent(revenueOfMonth(thisMonth), revenueOfMonth(thisMonth.minusMonths(1)));
    }

    public long getOrdersThisMonth() {
        return ordersOfMonth(firstDayOfThisMonth());
    }

    public double getOrdersGrowth() {
        LocalDate thisMonth = firstDayOfThisMonth();
        return growthPercent(BigDecimal.valueOf(ordersOfMonth(thisMonth)),
                BigDecimal.valueOf(ordersOfMonth(thisMonth.minusMonths(1))));
    }

    public long getTotalCustomers() {
        return userRepository.countCustomers();
    }

    public long getTotalBooks() {
        return bookRepository.count();
    }

    public List<RevenueByMonth> getRevenueLast6Months() {
        return orderRepository.getRevenueByMonth(toInstant(firstDayOfThisMonth().minusMonths(5)));
    }

    public List<RevenueByCategory> getRevenueByCategoryThisMonth() {
        LocalDate now = LocalDate.now();
        return orderRepository.getRevenueByCategory(now.getMonthValue(), now.getYear());
    }

    public List<Order> getTodayOrders() {
        LocalDate today = LocalDate.now();
        return orderRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(toInstant(today), toInstant(today.plusDays(1)));
    }

    private BigDecimal revenueOfMonth(LocalDate firstDay) {
        return orderRepository.sumRevenueBetween(OrderStatus.COMPLETED, toInstant(firstDay), toInstant(firstDay.plusMonths(1)));
    }

    private long ordersOfMonth(LocalDate firstDay) {
        return orderRepository.countOrdersBetween(toInstant(firstDay), toInstant(firstDay.plusMonths(1)));
    }

    /** % tăng trưởng so với kỳ trước; kỳ trước bằng 0 thì trả 100% (nếu có phát sinh) hoặc 0%. */
    private double growthPercent(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) {
            return current.signum() > 0 ? 100.0 : 0.0;
        }
        return current.subtract(previous).multiply(BigDecimal.valueOf(100))
                .divide(previous, 1, RoundingMode.HALF_UP).doubleValue();
    }

    private LocalDate firstDayOfThisMonth() {
        return LocalDate.now().withDayOfMonth(1);
    }

    private Instant toInstant(LocalDate date) {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant();
    }
}
