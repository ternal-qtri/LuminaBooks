package com.poly.lumina.service;

import com.poly.lumina.dto.CustomerAdminDTO;
import com.poly.lumina.dto.StaffAdminDTO;
import com.poly.lumina.dto.StaffDto;
import com.poly.lumina.dto.UserRegistrationDto;
import com.poly.lumina.entity.Role;
import com.poly.lumina.entity.User;
import com.poly.lumina.entity.UserRole;
import com.poly.lumina.entity.UserRoleId;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.exception.NotFoundException;
import com.poly.lumina.repository.RoleRepository;
import com.poly.lumina.repository.UserRepository;
import com.poly.lumina.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserService {

    public static final String ROLE_USER = "USER";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    // ===== Truy vấn =====

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng #" + id));
    }

    @Transactional(readOnly = true)
    public List<UserRole> getRoles(User user) {
        return userRoleRepository.findByUser(user);
    }

    @Transactional(readOnly = true)
    public Page<CustomerAdminDTO> searchCustomers(String keyword, Boolean isActive, Pageable pageable) {
        return userRepository.findCustomersWithStats(keyword, isActive, pageable);
    }

    @Transactional(readOnly = true)
    public Page<StaffAdminDTO> searchStaff(String keyword, Boolean isActive, String roleId, Pageable pageable) {
        return userRepository.findStaffWithRole(keyword, isActive, roleId, pageable);
    }

    // ===== Đăng ký / đăng nhập =====

    @Transactional
    public void register(UserRegistrationDto dto) {
        ensureUsernameAvailable(dto.getUsername());
        ensureEmailAvailable(dto.getEmail());

        User user = newUser(dto.getUsername(), dto.getEmail(), dto.getFullname());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        assignRole(userRepository.save(user), ROLE_USER);
    }

    /** Đăng nhập Google: dùng tài khoản có cùng email, chưa có thì tự tạo tài khoản khách hàng. */
    @Transactional
    public User findOrCreateGoogleUser(String email, String fullname, String googleId) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User user = newUser("google_" + googleId, email, fullname);
            user.setPassword(""); // không đăng nhập bằng mật khẩu được, có thể đặt qua "Quên mật khẩu"
            User saved = userRepository.save(user);
            assignRole(saved, ROLE_USER);
            return saved;
        });
    }

    // ===== Hồ sơ cá nhân =====

    @Transactional
    public void updateProfile(Long userId, String fullname, String phone, String address) {
        User user = getById(userId);
        user.setFullname(fullname);
        user.setPhone(phone);
        user.setAddress(address);
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword, String confirmPassword) {
        User user = getById(userId);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessException("Mật khẩu hiện tại không chính xác.");
        }
        setNewPassword(user, newPassword, confirmPassword);
    }

    /** Dùng chung cho đổi mật khẩu và đặt lại mật khẩu qua email. */
    public void setNewPassword(User user, String newPassword, String confirmPassword) {
        if (!Objects.equals(newPassword, confirmPassword)) {
            throw new BusinessException("Mật khẩu xác nhận không khớp.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
    }

    // ===== Quản trị =====

    @Transactional
    public void toggleLock(Long id) {
        User user = getById(id);
        user.setIsActive(!Boolean.TRUE.equals(user.getIsActive()));
    }

    @Transactional(readOnly = true)
    public StaffDto getStaffDto(Long id) {
        User user = getById(id);
        StaffDto dto = new StaffDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullname(user.getFullname());
        dto.setEmail(user.getEmail());
        dto.setIsActive(user.getIsActive());
        getRoles(user).stream().findFirst().ifPresent(ur -> dto.setRoleId(ur.getRole().getId()));
        return dto;
    }

    @Transactional
    public void saveStaff(StaffDto dto) {
        User user;
        if (dto.getId() == null) {
            if (!StringUtils.hasText(dto.getPassword())) {
                throw new BusinessException("Vui lòng nhập mật khẩu cho nhân viên mới");
            }
            ensureUsernameAvailable(dto.getUsername());
            ensureEmailAvailable(dto.getEmail());
            user = newUser(dto.getUsername(), dto.getEmail(), dto.getFullname());
        } else {
            user = getById(dto.getId());
            if (!user.getUsername().equals(dto.getUsername())) ensureUsernameAvailable(dto.getUsername());
            if (!user.getEmail().equals(dto.getEmail())) ensureEmailAvailable(dto.getEmail());
            user.setUsername(dto.getUsername());
            user.setEmail(dto.getEmail());
            user.setFullname(dto.getFullname());
            userRoleRepository.deleteAll(getRoles(user));
            userRoleRepository.flush(); // xóa role cũ trước khi gán role mới (cùng khóa chính)
        }
        user.setIsActive(dto.getIsActive());
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        assignRole(userRepository.save(user), dto.getRoleId());
    }

    // ===== Hàm phụ =====

    private User newUser(String username, String email, String fullname) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullname(fullname);
        user.setIsActive(true);
        user.setCreatedAt(Instant.now());
        return user;
    }

    private void assignRole(User user, String roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalStateException("Thiếu role " + roleId + " trong DB"));
        UserRoleId id = new UserRoleId();
        id.setUserId(user.getId());
        id.setRoleId(role.getId());

        UserRole userRole = new UserRole();
        userRole.setId(id);
        userRole.setUser(user);
        userRole.setRole(role);
        userRoleRepository.save(userRole);
    }

    private void ensureUsernameAvailable(String username) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new BusinessException("Tên đăng nhập đã tồn tại");
        }
    }

    private void ensureEmailAvailable(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new BusinessException("Email đã tồn tại");
        }
    }
}
