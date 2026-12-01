package com.jobconnect.service;

import com.jobconnect.entity.EmailVerificationToken;
import com.jobconnect.entity.User;
import com.jobconnect.exeption.BadRequestException;
import com.jobconnect.repository.EmailVerificationTokenRepository;
import com.jobconnect.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private  final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private  final EmailService emailService;
    private  final UserRepository userRepository;
    SecureRandom secureRandom = new SecureRandom();

    @Value("${app.frontend.verify-email-url}")
    private String verifyEmailUrl;

    @Transactional
    public  void generateVerification(User user){
        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        EmailVerificationToken verificationToken=
                emailVerificationTokenRepository.findByUserId(user.getId())
                        .orElseGet(EmailVerificationToken::new);
        verificationToken.setUser(user);
        verificationToken.setToken(token);

        // Token expires after 24 hours
        verificationToken.setExpiryDate(
                LocalDateTime.now().plusHours(24)
        );

        verificationToken.setUsed(false);

        emailVerificationTokenRepository.save(verificationToken);

        // Create verification link
        String verificationLink =
                verifyEmailUrl + "?token=" + token;

        // Prepare email
        String subject = "Verify Your JobConnect Email";

        String body = """
                Hello %s,

                Thank you for registering with JobConnect.

                Please click the link below to verify your email:

                %s

                This link expires in 24 hours.

                Regards,
                JobConnect Team
                """.formatted(
                user.getFullname(),
                verificationLink
        );

        emailService.sendEmail(
                user.getEmail(),
                subject,
                body
        );

    }
    public void verifyEmail(String token) {

        EmailVerificationToken verificationToken = emailVerificationTokenRepository
                .findByToken(token)
                .orElseThrow(() -> new BadRequestException(
                        "Invalid verification token"
                ));

        if (verificationToken.isUsed()) {
            throw new BadRequestException("Verification token already used");
        }

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Verification token has expired");
        }

        User user = verificationToken.getUser();

        user.setEmailVerified(true);
        userRepository.save(user);

        verificationToken.setUsed(true);
        emailVerificationTokenRepository.save(verificationToken);
    }
}
