package com.jobconnect.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    @Email(message = "Enter valid email")
    @NotBlank(message = "Email is required")
    private  String email;
    @NotBlank(message = "password is required")
    private String password;
}
