package com.poly.lumina.controller.admin;

import com.poly.lumina.dto.CustomerAdminDTO;
import com.poly.lumina.dto.StaffAdminDTO;
import com.poly.lumina.dto.StaffDto;
import com.poly.lumina.entity.User;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Set;

/** Quản lý khách hàng và nhân viên (chỉ ADMIN, xem SecurityConfig). */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private static final int PAGE_SIZE = 10;
    private static final Set<String> CUSTOMER_SORTS = Set.of("totalOrders", "totalSpending");

    private final UserService userService;

    /** Thông tin khách hàng trả về cho popup chi tiết (không kèm mật khẩu). */
    public record UserDetailResponse(Long id, String username, String fullname, String email,
                                     String phone, String address, Boolean isActive, Instant createdAt) {
        static UserDetailResponse from(User u) {
            return new UserDetailResponse(u.getId(), u.getUsername(), u.getFullname(), u.getEmail(),
                    u.getPhone(), u.getAddress(), u.getIsActive(), u.getCreatedAt());
        }
    }

    @GetMapping("/users")
    public String customers(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Boolean isActive,
                            @RequestParam(defaultValue = "totalOrders") String sortBy,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        String sortField = CUSTOMER_SORTS.contains(sortBy) ? sortBy : "totalOrders";
        Page<CustomerAdminDTO> customerPage = userService.searchCustomers(keyword, isActive,
                PageRequest.of(page, PAGE_SIZE, Sort.by(Sort.Direction.DESC, sortField)));

        model.addAttribute("users", customerPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("isActive", isActive);
        model.addAttribute("sortBy", sortField);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", customerPage.getTotalPages());
        return "page/admin/users";
    }

    @GetMapping("/users/{id}")
    @ResponseBody
    public UserDetailResponse customerDetail(@PathVariable Long id) {
        return UserDetailResponse.from(userService.getById(id));
    }

    @PostMapping("/users/{id}/toggle-lock")
    public String toggleLock(@PathVariable Long id,
                             @RequestParam(defaultValue = "/admin/users") String redirectUrl) {
        userService.toggleLock(id);
        // Chỉ cho quay về trang quản trị nội bộ, tránh open redirect
        return "redirect:" + (redirectUrl.startsWith("/admin/") ? redirectUrl : "/admin/users");
    }

    @GetMapping("/staff")
    public String staff(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Boolean isActive,
                        @RequestParam(required = false) String roleId,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        Page<StaffAdminDTO> staffPage = userService.searchStaff(keyword, isActive, roleId, PageRequest.of(page, PAGE_SIZE));

        model.addAttribute("staffs", staffPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("isActive", isActive);
        model.addAttribute("roleId", roleId);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", staffPage.getTotalPages());
        return "page/admin/staff";
    }

    @GetMapping("/staff/form")
    public String createStaffForm(Model model) {
        model.addAttribute("staffDto", new StaffDto());
        return "page/admin/staff-form";
    }

    @GetMapping("/staff/form/{id}")
    public String editStaffForm(@PathVariable Long id, Model model) {
        model.addAttribute("staffDto", userService.getStaffDto(id));
        return "page/admin/staff-form";
    }

    @PostMapping("/staff/save")
    public String saveStaff(@Valid @ModelAttribute("staffDto") StaffDto staffDto,
                            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "page/admin/staff-form";
        }
        try {
            userService.saveStaff(staffDto);
            return "redirect:/admin/staff?success=true";
        } catch (BusinessException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "page/admin/staff-form";
        }
    }
}
