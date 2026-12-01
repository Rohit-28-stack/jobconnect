package com.jobconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JobSeekerProfileRequest {
    @NotBlank(message = "Phone number is required")
    private String phone;

    @NotBlank(message = "Location is required")
    private String location;

    @NotBlank(message = "Professional headline is required")
    private String headline;

    @Size(max = 2000, message = "Summary cannot exceed 2000 characters")
    private String summary;

    private String resumeUrl;


}
