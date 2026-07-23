package com.poly.lumina.service;

import com.poly.lumina.dto.RevenueByCategory;
import com.poly.lumina.dto.RevenueByMonth;
import com.poly.lumina.entity.Order;
import com.poly.lumina.repository.BookRepository;
import com.poly.lumina.repository.OrderRepository;
import com.poly.lumina.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Service
public class DashboardService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    public BigDecimal getTotalRevenueCurrentMonth() {
        ZonedDateTime start = ZonedDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        ZonedDateTime end = start.plusMonths(1).minusNanos(1);
        return orderRepository.getTotalRevenueBetween("COMPLETED", start.toInstant(), end.toInstant());
    }

    public double getRevenueGrowth() {
        ZonedDateTime currentStart = ZonedDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        ZonedDateTime currentEnd = currentStart.plusMonths(1).minusNanos(1);
        ZonedDateTime prevStart = currentStart.minusMonths(1);
        ZonedDateTime prevEnd = currentStart.minusNanos(1);

        BigDecimal current = orderRepository.getTotalRevenueBetween("COMPLETED", currentStart.toInstant(), currentEnd.toInstant());
        BigDecimal prev = orderRepository.getTotalRevenueBetween("COMPLETED", prevStart.toInstant(), prevEnd.toInstant());

        if (prev.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0;
        }
        return current.subtract(prev).divide(prev, 3, java.math.RoundingMode.HALF_UP).doubleValue() * 100.0;
    }

    public long getTotalOrdersCurrentMonth() {
        ZonedDateTime start = ZonedDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        ZonedDateTime end = start.plusMonths(1).minusNanos(1);
        return orderRepository.countTotalOrdersBetween(start.toInstant(), end.toInstant());
    }

    public double getOrdersGrowth() {
        ZonedDateTime currentStart = ZonedDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        ZonedDateTime currentEnd = currentStart.plusMonths(1).minusNanos(1);
        ZonedDateTime prevStart = currentStart.minusMonths(1);
        ZonedDateTime prevEnd = currentStart.minusNanos(1);

        long current = orderRepository.countTotalOrdersBetween(currentStart.toInstant(), currentEnd.toInstant());
        long prev = orderRepository.countTotalOrdersBetween(prevStart.toInstant(), prevEnd.toInstant());

        if (prev == 0) {
            return current > 0 ? 100.0 : 0.0;
        }
        return (double) (current - prev) / prev * 100.0;
    }

    public long getTotalCustomers() {
        return userRepository.countCustomers();
    }

    public long getTotalBooks() {
        return bookRepository.count();
    }

    public List<RevenueByMonth> getRevenueLast6Months() {
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime start = now.minusMonths(5).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        return orderRepository.getRevenueByMonth(start.toInstant());
    }

    public List<RevenueByCategory> getRevenueByCategoryCurrentMonth() {
        LocalDate now = LocalDate.now();
        return orderRepository.getRevenueByCategory(now.getMonthValue(), now.getYear());
    }

    public List<Order> getTodayOrders() {
        ZonedDateTime startOfDay = ZonedDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        ZonedDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);
        return orderRepository.findTodayOrders(startOfDay.toInstant(), endOfDay.toInstant());
    }
}
