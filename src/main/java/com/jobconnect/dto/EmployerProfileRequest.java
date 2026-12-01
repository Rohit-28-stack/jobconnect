package com.jobconnect.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployerProfileRequest {
    @NotBlank(message = "Company name is required")
    private  String companyname;

    private String website;

    private  String location;
    @NotBlank(message = "Company Location is required")
    @Size(max=1000,message = "Description cannot exceed 1000 character")

    private  String description;
}


