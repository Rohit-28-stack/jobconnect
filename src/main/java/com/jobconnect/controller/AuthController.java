package com.jobconnect.controller;

import com.jobconnect.dto.*;
import com.jobconnect.service.AuthService;
import com.jobconnect.service.EmailVerificationService;
import com.jobconnect.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private  final AuthService authService;
    private  final PasswordResetService passwordResetService;
    private  final EmailVerificationService emailVerificationService;

    public  AuthController(AuthService authService,
                           PasswordResetService passwordResetService,
                           EmailVerificationService emailVerificationService){
        this.authService= authService;
        this.passwordResetService=passwordResetService;
        this.emailVerificationService=emailVerificationService;
    }
    @PostMapping("/register")
    public ResponseEntity<String>register(@Valid @RequestBody
                                          RegisterRequest registerRequest){

        System.out.println("REGISTER API REACHED");
       String responce= authService.register(registerRequest);
       return  ResponseEntity.ok(responce);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponce>login(@Valid @RequestBody LoginRequest request){
        LoginResponce responce=authService.login(request);
        return ResponseEntity.ok(responce);
    }

    @PostMapping("/register/employer")
    public  ResponseEntity<String>registerEmployer(@Valid @RequestBody RegisterRequest request){
        String responce=authService.registerEmployer(request);
        return ResponseEntity.ok(responce);

    }
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        System.out.println(
                "MAIL_USERNAME: " + System.getenv("MAIL_USERNAME")
        );

        System.out.println(
                "MAIL_PASSWORD present: " +
                        (System.getenv("MAIL_PASSWORD") != null)
        );

        passwordResetService.generateResetToken(
                request.getEmail()
        );

        return ResponseEntity.ok(
                "If an account exists with this email, " +
                        "a password reset link will be sent."
        );

    }
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(request);

        return ResponseEntity.ok("Password reset successfully");
    }
    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(
            @RequestParam String token) {

        emailVerificationService.verifyEmail(token);

        return ResponseEntity.ok("Email verified successfully");
    }
}
