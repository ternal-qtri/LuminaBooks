package com.poly.lumina.controller.auth;

import com.poly.lumina.dto.UserRegistrationDto;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.service.PasswordResetService;
import com.poly.lumina.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final PasswordResetService passwordResetService;

    @GetMapping("/login")
    public String login() {
        return "page/auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("userDto", new UserRegistrationDto());
        return "page/auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("userDto") UserRegistrationDto userDto,
                           BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "page/auth/register";
        }
        try {
            userService.register(userDto);
            return "redirect:/auth/login?registered=true";
        } catch (BusinessException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "page/auth/register";
        }
    }

    // ===== Quên mật khẩu =====

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "page/auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam String email, RedirectAttributes ra) {
        try {
            passwordResetService.requestReset(email);
        } catch (MailException e) {
            log.error("Gửi mail đặt lại mật khẩu thất bại", e);
            ra.addFlashAttribute("errorMessage", "Không gửi được email, vui lòng thử lại sau.");
            return "redirect:/auth/forgot-password";
        }
        ra.addFlashAttribute("successMessage",
                "Nếu email đã được đăng ký, bạn sẽ nhận được link đặt lại mật khẩu trong vài phút.");
        return "redirect:/auth/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        model.addAttribute("tokenValid", passwordResetService.isValid(token));
        return "page/auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token,
                                @RequestParam String newPassword,
                                @RequestParam String confirmPassword,
                                Model model) {
        try {
            passwordResetService.resetPassword(token, newPassword, confirmPassword);
            return "redirect:/auth/login?reset=true";
        } catch (BusinessException e) {
            model.addAttribute("token", token);
            model.addAttribute("tokenValid", passwordResetService.isValid(token));
            model.addAttribute("errorMessage", e.getMessage());
            return "page/auth/reset-password";
        }
    }
}
