package com.jobconnect.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    @NotBlank(message = "Name is Required")
    private  String fullname;
    @Email(message = "Enter a valid Email")
    @NotBlank(message = "Email is Required")
    private String email;
    @Size(message = "Password must contain atleast 8 character")
    @NotBlank(message = "Password is Required")
    private String password;
}
