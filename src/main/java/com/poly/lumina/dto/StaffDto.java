package com.poly.lumina.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class StaffDto {
    private Long id;

    @NotBlank(message = "Vui lòng nhập tên đăng nhập")
    private String username;

    @NotBlank(message = "Vui lòng nhập họ và tên")
    private String fullname;

    @NotBlank(message = "Vui lòng nhập email")
    @Email(message = "Email không hợp lệ")
    private String email;

    /** Bắt buộc khi thêm mới; để trống khi sửa nghĩa là giữ mật khẩu cũ. */
    private String password;

    private Boolean isActive = true;

    @Pattern(regexp = "STAFF|ADMIN", message = "Vai trò không hợp lệ")
    private String roleId = "STAFF";
}
