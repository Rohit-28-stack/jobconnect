package com.jobconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UsersProfileResponce {
    private Long id;
    private String fullname;
    private String email;
    private  String role;

}
