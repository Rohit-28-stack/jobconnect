package com.jobconnect.dto;


import com.jobconnect.enums.EmploymentType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class JobRequest {
    @NotBlank(message = "Job title is required")
    private String title;
    @NotBlank(message = "Job description is required")
    private String description;
    @NotBlank(message = "Job location  is required")
    private String location;
   @NotNull(message = "Employment type is required")
    private EmploymentType employmentType;
    @DecimalMin(value = "0.0", message = "Minimum salary cannot be negative")

    private BigDecimal minimumSalary;
    @DecimalMin(value = "0.0", message = "Maximum salary cannot be negative")
    private BigDecimal maximumSalary;
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experienceRequired;
}
