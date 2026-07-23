package com.poly.lumina.service;

import com.poly.lumina.dto.CustomerAdminDTO;
import com.poly.lumina.dto.StaffAdminDTO;
import com.poly.lumina.entity.User;
import com.poly.lumina.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public Page<CustomerAdminDTO> getCustomersWithStats(String keyword, Boolean isActive, Pageable pageable) {
        return userRepository.findCustomersWithStats(keyword, isActive, pageable);
    }

    public Page<StaffAdminDTO> getStaffWithRole(String keyword, Boolean isActive, String roleId, Pageable pageable) {
        return userRepository.findStaffWithRole(keyword, isActive, roleId, pageable);
    }

    public void toggleLock(Long id) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setIsActive(!user.getIsActive());
            userRepository.save(user);
        }
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Autowired
    private com.poly.lumina.repository.RoleRepository roleRepository;

    @Autowired
    private com.poly.lumina.repository.UserRoleRepository userRoleRepository;

    public void registerUser(com.poly.lumina.dto.UserRegistrationDto dto, org.springframework.security.crypto.password.PasswordEncoder passwordEncoderParam, com.poly.lumina.repository.RoleRepository roleRepositoryParam, com.poly.lumina.repository.UserRoleRepository userRoleRepositoryParam) {
        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại");
        }
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Email đã tồn tại");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setFullname(dto.getFullname());
        user.setPassword(passwordEncoderParam.encode(dto.getPassword()));
        user.setIsActive(true);
        user.setCreatedAt(java.time.Instant.now());

        user = userRepository.save(user);

        java.util.Optional<com.poly.lumina.entity.Role> roleOpt = roleRepositoryParam.findById("USER");
        if (roleOpt.isPresent()) {
            com.poly.lumina.entity.UserRole userRole = new com.poly.lumina.entity.UserRole();
            com.poly.lumina.entity.UserRoleId userRoleId = new com.poly.lumina.entity.UserRoleId();
            userRoleId.setUserId(user.getId());
            userRoleId.setRoleId(roleOpt.get().getId());
            userRole.setId(userRoleId);
            userRole.setUser(user);
            userRole.setRole(roleOpt.get());
            userRoleRepositoryParam.save(userRole);
        }
    }

    public void saveStaff(com.poly.lumina.dto.StaffDto dto) {
        User user;
        if (dto.getId() != null) {
            user = userRepository.findById(dto.getId()).orElseThrow(() -> new RuntimeException("Nhân viên không tồn tại"));
            // Update
            if (!user.getUsername().equals(dto.getUsername()) && userRepository.findByUsername(dto.getUsername()).isPresent()) {
                throw new RuntimeException("Tên đăng nhập đã tồn tại");
            }
            if (!user.getEmail().equals(dto.getEmail()) && userRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new RuntimeException("Email đã tồn tại");
            }
            user.setUsername(dto.getUsername());
            user.setEmail(dto.getEmail());
            user.setFullname(dto.getFullname());
            user.setIsActive(dto.getIsActive());
            if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            }
            userRepository.save(user);
            
            // Delete old roles and set new
            java.util.List<com.poly.lumina.entity.UserRole> oldRoles = userRoleRepository.findByUser(user);
            userRoleRepository.deleteAll(oldRoles);
        } else {
            // Add new
            if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
                throw new RuntimeException("Tên đăng nhập đã tồn tại");
            }
            if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
                throw new RuntimeException("Email đã tồn tại");
            }
            user = new User();
            user.setUsername(dto.getUsername());
            user.setEmail(dto.getEmail());
            user.setFullname(dto.getFullname());
            user.setIsActive(dto.getIsActive());
            user.setCreatedAt(java.time.Instant.now());
            if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            } else {
                user.setPassword(passwordEncoder.encode("123456")); // default password
            }
            user = userRepository.save(user);
        }

        // Add role
        com.poly.lumina.entity.Role role = roleRepository.findById(dto.getRoleId()).orElseThrow(() -> new RuntimeException("Role không tồn tại"));
        com.poly.lumina.entity.UserRole userRole = new com.poly.lumina.entity.UserRole();
        com.poly.lumina.entity.UserRoleId userRoleId = new com.poly.lumina.entity.UserRoleId();
        userRoleId.setUserId(user.getId());
        userRoleId.setRoleId(role.getId());
        userRole.setId(userRoleId);
        userRole.setUser(user);
        userRole.setRole(role);
        userRoleRepository.save(userRole);
    }

    public com.poly.lumina.dto.StaffDto getStaffDtoById(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) return null;
        com.poly.lumina.dto.StaffDto dto = new com.poly.lumina.dto.StaffDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullname(user.getFullname());
        dto.setEmail(user.getEmail());
        dto.setIsActive(user.getIsActive());
        java.util.List<com.poly.lumina.entity.UserRole> roles = userRoleRepository.findByUser(user);
        if (roles != null && !roles.isEmpty()) {
            dto.setRoleId(roles.get(0).getRole().getId());
        }
        return dto;
    }
}
