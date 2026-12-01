package com.jobconnect.service;

import com.jobconnect.dto.ResetPasswordRequest;
import com.jobconnect.entity.PasswordResetToken;
import com.jobconnect.entity.User;
import com.jobconnect.exeption.BadRequestException;
import com.jobconnect.exeption.ResourceNotFoundException;
import com.jobconnect.repository.PasswordResetTokenRepository;
import com.jobconnect.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PasswordResetService {
    private  final UserRepository userRepository;
    private  final PasswordResetTokenRepository tokenRepository;
    private  final  EmailService emailService;
    private  final SecureRandom secureRandom=new SecureRandom();
    private  final PasswordEncoder passwordEncoder;


    @Value("${app.frontend.reset-password-url}")
    private  String resetPasswordUrl;

    @Transactional
    public void  generateResetToken(String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));
        if (user == null) {
            return;
        }

        byte[] randomBytes=new byte[32];

        secureRandom.nextBytes(randomBytes);

        String token= Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        PasswordResetToken resetToken=tokenRepository.findByUserId(user.getId())
                .orElseGet(PasswordResetToken::new);

        resetToken.setUser(user);
        resetToken.setToken(token);
        resetToken.setExpiryDate(
                LocalDateTime.now().plusMinutes(15));
        resetToken.setUsed(false);

        tokenRepository.save(resetToken);
        String resetLink =
                resetPasswordUrl + "?token=" + token;
        String subject = "JobConnect Password Reset";

        String body = """
                Hello %s,

                We received a request to reset your password.

                Click the link below to reset your password:

                %s

                This link expires in 15 minutes.

                If you did not request this, please ignore this email.

                Regards,
                JobConnect Team
                """.formatted(
                user.getFullname()  ,
                resetLink
        );
        emailService.sendEmail(
                user.getEmail(),
                subject,
                body
        );


    }

    @Transactional
    public  void resetPassword(ResetPasswordRequest request){
        PasswordResetToken resetToken=tokenRepository.findByToken(request.getToken())
                .orElseThrow(()->new BadRequestException("Invalid password reset Token"));

        if (resetToken.isUsed()) {
            throw new BadRequestException(
                    "Password reset token has already been used");
        }
        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException(
                    "Password reset token has expired");
        }
        User user=resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);


    }
}
