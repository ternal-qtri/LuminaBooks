package com.poly.lumina.controller.client;

import com.poly.lumina.entity.User;
import com.poly.lumina.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/auth/login";
        }
        
        Optional<User> optionalUser = userRepository.findByUsername(authentication.getName());
        if (optionalUser.isPresent()) {
            model.addAttribute("user", optionalUser.get());
        } else {
            return "redirect:/auth/login";
        }
        
        return "page/client/profile";
    }
    
    @PostMapping("/profile/update-info")
    public String updateInfo(Authentication authentication, 
                             @RequestParam("fullname") String fullname,
                             @RequestParam("phone") String phone,
                             @RequestParam("address") String address,
                             RedirectAttributes redirectAttributes) {
                             
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/auth/login";
        }
        
        Optional<User> optionalUser = userRepository.findByUsername(authentication.getName());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            user.setFullname(fullname);
            user.setPhone(phone);
            user.setAddress(address);
            userRepository.save(user);
            
            redirectAttributes.addFlashAttribute("success", "Cập nhật thông tin thành công!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng.");
        }
        
        return "redirect:/profile";
    }
    
    @PostMapping("/profile/update-password")
    public String updatePassword(Authentication authentication,
                                 @RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
                                 
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/auth/login";
        }
        
        Optional<User> optionalUser = userRepository.findByUsername(authentication.getName());
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                redirectAttributes.addFlashAttribute("error", "Mật khẩu hiện tại không chính xác.");
                return "redirect:/profile";
            }
            
            if (!newPassword.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("error", "Mật khẩu xác nhận không khớp.");
                return "redirect:/profile";
            }
            
            if (newPassword.length() < 6) {
                redirectAttributes.addFlashAttribute("error", "Mật khẩu mới phải có ít nhất 6 ký tự.");
                return "redirect:/profile";
            }
            
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            
            redirectAttributes.addFlashAttribute("success", "Đổi mật khẩu thành công!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng.");
        }
        
        return "redirect:/profile";
    }

}
