package com.poly.lumina.repository;

import com.poly.lumina.dto.RevenueByCategory;
import com.poly.lumina.dto.RevenueByMonth;
import com.poly.lumina.entity.Order;
import com.poly.lumina.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = :status AND o.createdAt >= :start AND o.createdAt < :end")
    BigDecimal sumRevenueBetween(@Param("status") OrderStatus status, @Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :start AND o.createdAt < :end")
    long countOrdersBetween(@Param("start") Instant start, @Param("end") Instant end);

    @Query(value = "SELECT MONTH(created_at) AS month, YEAR(created_at) AS year, SUM(total_amount) AS revenue " +
                   "FROM orders " +
                   "WHERE status = 'COMPLETED' AND created_at >= :startDate " +
                   "GROUP BY YEAR(created_at), MONTH(created_at) " +
                   "ORDER BY year ASC, month ASC", nativeQuery = true)
    List<RevenueByMonth> getRevenueByMonth(@Param("startDate") Instant startDate);

    @Query(value = "SELECT c.name AS categoryName, SUM(od.price * od.quantity) AS revenue " +
                   "FROM order_details od " +
                   "JOIN orders o ON od.order_id = o.id " +
                   "JOIN books b ON od.book_id = b.id " +
                   "JOIN categories c ON b.category_id = c.id " +
                   "WHERE o.status = 'COMPLETED' AND MONTH(o.created_at) = :month AND YEAR(o.created_at) = :year " +
                   "GROUP BY c.name", nativeQuery = true)
    List<RevenueByCategory> getRevenueByCategory(@Param("month") int month, @Param("year") int year);

    List<Order> findByCreatedAtBetweenOrderByCreatedAtDesc(Instant start, Instant end);

    List<Order> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
