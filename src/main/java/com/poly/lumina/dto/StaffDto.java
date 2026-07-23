package com.poly.lumina.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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

    // password có thể rỗng khi update
    private String password;

    private Boolean isActive = true;

    @NotBlank(message = "Vui lòng chọn vai trò")
    private String roleId = "STAFF";
}
