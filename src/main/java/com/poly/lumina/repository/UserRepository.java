package com.poly.lumina.repository;

import com.poly.lumina.entity.User;
import com.poly.lumina.dto.CustomerAdminDTO;
import com.poly.lumina.dto.StaffAdminDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    @Query("SELECT u AS user, COUNT(o) AS totalOrders, COALESCE(SUM(o.totalAmount), 0) AS totalSpending " +
           "FROM User u " +
           "JOIN UserRole ur ON ur.user = u " +
           "LEFT JOIN Order o ON o.user = u " +
           "WHERE ur.role.id = 'USER' " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(u.fullname) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:isActive IS NULL OR u.isActive = :isActive) " +
           "GROUP BY u")
    Page<CustomerAdminDTO> findCustomersWithStats(@Param("keyword") String keyword, @Param("isActive") Boolean isActive, Pageable pageable);

    @Query("SELECT u AS user, r.name AS roleName " +
           "FROM User u " +
           "JOIN UserRole ur ON ur.user = u " +
           "JOIN Role r ON r = ur.role " +
           "WHERE (r.id = 'STAFF' OR r.id = 'ADMIN') " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(u.fullname) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:isActive IS NULL OR u.isActive = :isActive) " +
           "AND (:roleId IS NULL OR :roleId = '' OR r.id = :roleId)")
    Page<StaffAdminDTO> findStaffWithRole(@Param("keyword") String keyword, @Param("isActive") Boolean isActive, @Param("roleId") String roleId, Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u JOIN UserRole ur ON ur.user = u WHERE ur.role.id = 'USER'")
    long countCustomers();

}
