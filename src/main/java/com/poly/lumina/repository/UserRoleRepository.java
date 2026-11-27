package com.poly.lumina.repository;

import com.poly.lumina.entity.UserRole;
import com.poly.lumina.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

import com.poly.lumina.entity.User;
import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
    List<UserRole> findByUser(User user);
}
