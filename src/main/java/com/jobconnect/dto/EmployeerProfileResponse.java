package com.jobconnect.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class EmployeerProfileResponse {
    private Long Id;
    private String companyname;
    private String website;
    private String location;
    private String description;

}