package com.poly.lumina.controller.admin;

import com.poly.lumina.dto.CustomerAdminDTO;
import com.poly.lumina.dto.StaffAdminDTO;
import com.poly.lumina.entity.User;
import com.poly.lumina.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminUserController {

    @Autowired
    private UserService userService;

    @GetMapping("/users")
    public String users(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "totalOrders") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Sort sort = Sort.by(Sort.Direction.DESC, sortBy);
        Pageable pageable = PageRequest.of(page, 10, sort);

        Page<CustomerAdminDTO> customerPage = userService.getCustomersWithStats(keyword, isActive, pageable);

        model.addAttribute("users", customerPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("isActive", isActive);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", customerPage.getTotalPages());

        return "page/admin/users";
    }

    @GetMapping("/staff")
    public String staff(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String roleId,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Pageable pageable = PageRequest.of(page, 10);
        Page<StaffAdminDTO> staffPage = userService.getStaffWithRole(keyword, isActive, roleId, pageable);

        model.addAttribute("staffs", staffPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("isActive", isActive);
        model.addAttribute("roleId", roleId);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", staffPage.getTotalPages());

        return "page/admin/staff";
    }

    @PostMapping("/users/{id}/toggle-lock")
    public String toggleLockUser(@PathVariable Long id, @RequestParam(defaultValue = "/admin/users") String redirectUrl) {
        userService.toggleLock(id);
        return "redirect:" + redirectUrl;
    }

    @GetMapping("/users/{id}")
    @ResponseBody
    public ResponseEntity<User> getUserDetail(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user != null) {
            // Nullify password before sending to client for security
            user.setPassword(null);
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/staff/form")
    public String showAddStaffForm(Model model) {
        model.addAttribute("staffDto", new com.poly.lumina.dto.StaffDto());
        return "page/admin/staff-form";
    }

    @GetMapping("/staff/form/{id}")
    public String showEditStaffForm(@PathVariable Long id, Model model) {
        com.poly.lumina.dto.StaffDto staffDto = userService.getStaffDtoById(id);
        if (staffDto == null) {
            return "redirect:/admin/staff?error=NotFound";
        }
        model.addAttribute("staffDto", staffDto);
        return "page/admin/staff-form";
    }

    @PostMapping("/staff/save")
    public String saveStaff(@jakarta.validation.Valid @ModelAttribute("staffDto") com.poly.lumina.dto.StaffDto staffDto, org.springframework.validation.BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "page/admin/staff-form";
        }
        try {
            userService.saveStaff(staffDto);
            return "redirect:/admin/staff?success=true";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "page/admin/staff-form";
        }
    }
}
