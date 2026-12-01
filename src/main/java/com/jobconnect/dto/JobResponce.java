package com.jobconnect.dto;

import com.jobconnect.enums.EmploymentType;
import com.jobconnect.enums.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobResponce {
    private Long id;
    private String title;
    private String description;
    private String location;
    private EmploymentType employmentType;
    private BigDecimal minimumSalary;
    private BigDecimal maximumSalary;
    private Integer experienceRequired;
    private JobStatus status;
    private String companyName;
    private LocalDateTime createdAt;
}
