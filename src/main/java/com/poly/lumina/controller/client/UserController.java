package com.poly.lumina.controller.client;

import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.security.CustomUserDetails;
import com.poly.lumina.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        model.addAttribute("user", userService.getById(principal.getId()));
        return "page/client/profile";
    }

    @PostMapping("/profile/update-info")
    public String updateInfo(@AuthenticationPrincipal CustomUserDetails principal,
                             @RequestParam String fullname,
                             @RequestParam String phone,
                             @RequestParam String address,
                             RedirectAttributes ra) {
        userService.updateProfile(principal.getId(), fullname, phone, address);
        principal.getUser().setFullname(fullname); // cập nhật tên hiển thị trên header ngay
        ra.addFlashAttribute("success", "Cập nhật thông tin thành công!");
        return "redirect:/profile";
    }

    @PostMapping("/profile/update-password")
    public String updatePassword(@AuthenticationPrincipal CustomUserDetails principal,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes ra) {
        try {
            userService.changePassword(principal.getId(), currentPassword, newPassword, confirmPassword);
            ra.addFlashAttribute("success", "Đổi mật khẩu thành công!");
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}
