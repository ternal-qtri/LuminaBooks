package com.poly.lumina.repository;

import com.poly.lumina.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface BookRepository extends JpaRepository<Book, Long> {

    /** activeOnly = true: chỉ lấy sách đang bán (trang khách); false: lấy tất cả (trang quản trị). */
    @Query("SELECT b FROM Book b WHERE " +
            "(:activeOnly = false OR b.isActive = true) " +
            "AND (:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:categoryId IS NULL OR b.category.id = :categoryId) " +
            "AND (:minPrice IS NULL OR b.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR b.price <= :maxPrice)")
    Page<Book> findByFilters(
            @Param("activeOnly") boolean activeOnly,
            @Param("keyword") String keyword,
            @Param("categoryId") Integer categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    @Query("SELECT b FROM Book b LEFT JOIN OrderDetail od ON b = od.book " +
            "WHERE b.isActive = true GROUP BY b ORDER BY COALESCE(SUM(od.quantity), 0) DESC")
    Page<Book> findTopSellingBooks(Pageable pageable);

    boolean existsByCategory_Id(Integer categoryId);
}
