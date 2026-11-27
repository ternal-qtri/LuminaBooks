package com.poly.lumina.security;

import com.poly.lumina.entity.User;
import com.poly.lumina.entity.UserRole;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.List;
import java.util.Map;

/**
 * Thông tin người dùng đang đăng nhập, dùng chung cho đăng nhập form và Google.
 * Lấy trong controller bằng {@code @AuthenticationPrincipal CustomUserDetails principal}.
 */
@Getter
public class CustomUserDetails implements UserDetails, OAuth2User {

    private final User user;
    private final List<GrantedAuthority> authorities;
    private final Map<String, Object> attributes;

    public CustomUserDetails(User user, List<UserRole> userRoles) {
        this(user, userRoles, Map.of());
    }

    public CustomUserDetails(User user, List<UserRole> userRoles, Map<String, Object> attributes) {
        this.user = user;
        this.authorities = userRoles.stream()
                .<GrantedAuthority>map(ur -> new SimpleGrantedAuthority("ROLE_" + ur.getRole().getId()))
                .toList();
        this.attributes = attributes;
    }

    public Long getId() {
        return user.getId();
    }

    public String getFullname() {
        return user.getFullname();
    }

    public boolean isStaff() {
        return authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_STAFF"));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(user.getIsActive());
    }

    /** Tên định danh của OAuth2User; dùng username để thống nhất với đăng nhập form. */
    @Override
    public String getName() {
        return user.getUsername();
    }
}
