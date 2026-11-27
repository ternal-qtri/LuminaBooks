package com.poly.lumina.service;

import com.poly.lumina.entity.PasswordResetToken;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.repository.PasswordResetTokenRepository;
import com.poly.lumina.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/** Quên mật khẩu: gửi link chứa token qua email, token dùng 1 lần và hết hạn sau 15 phút. */
@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final UserService userService;
    private final MailService mailService;

    @Value("${app.base-url}")
    private String baseUrl;

    /** Email không tồn tại thì im lặng bỏ qua, để người ngoài không dò được email nào đã đăng ký. */
    @Transactional
    public void requestReset(String email) {
        userRepository.findByEmail(email.trim()).ifPresent(user -> {
            PasswordResetToken token = new PasswordResetToken();
            token.setToken(UUID.randomUUID().toString());
            token.setUser(user);
            token.setExpiresAt(Instant.now().plus(TOKEN_LIFETIME));
            tokenRepository.save(token);

            String link = baseUrl + "/auth/reset-password?token=" + token.getToken();
            mailService.send(user.getEmail(), "[Lumina] Đặt lại mật khẩu",
                    "Xin chào " + user.getFullname() + ",\n\n"
                    + "Bấm vào link sau để đặt lại mật khẩu (hiệu lực 15 phút):\n" + link + "\n\n"
                    + "Nếu bạn không yêu cầu, hãy bỏ qua email này.");
        });
    }

    @Transactional(readOnly = true)
    public boolean isValid(String token) {
        return tokenRepository.findByToken(token).map(PasswordResetToken::isUsable).orElse(false);
    }

    @Transactional
    public void resetPassword(String token, String newPassword, String confirmPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .filter(PasswordResetToken::isUsable)
                .orElseThrow(() -> new BusinessException("Link đặt lại mật khẩu không hợp lệ hoặc đã hết hạn."));
        userService.setNewPassword(resetToken.getUser(), newPassword, confirmPassword);
        resetToken.setUsed(true);
    }
}
