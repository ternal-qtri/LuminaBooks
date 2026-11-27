package com.poly.lumina.config;

import com.poly.lumina.dto.StaffDto;
import com.poly.lumina.entity.Role;
import com.poly.lumina.repository.RoleRepository;
import com.poly.lumina.repository.UserRepository;
import com.poly.lumina.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

/** Chạy một lần khi khởi động: tạo các role và tài khoản admin đầu tiên nếu DB còn trống. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Map<String, String> ROLES = Map.of(
            "USER", "Khách hàng",
            "STAFF", "Nhân viên",
            "ADMIN", "Quản trị viên");

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Value("${ADMIN_USERNAME:admin}")
    private String adminUsername;

    @Value("${ADMIN_EMAIL:admin@lumina.local}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        ROLES.forEach((id, name) -> {
            if (!roleRepository.existsById(id)) {
                Role role = new Role();
                role.setId(id);
                role.setName(name);
                roleRepository.save(role);
            }
        });

        if (userRepository.findByUsername(adminUsername).isEmpty() && !adminPassword.isBlank()) {
            StaffDto admin = new StaffDto();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setFullname("Quản Trị Viên");
            admin.setPassword(adminPassword);
            admin.setRoleId("ADMIN");
            userService.saveStaff(admin);
            log.info("Đã tạo tài khoản admin '{}'", adminUsername);
        }
    }
}
