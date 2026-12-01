package com.jobconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponce {
    private String email;
    private String message;
    private  String token;
    private String tokenType;
}
