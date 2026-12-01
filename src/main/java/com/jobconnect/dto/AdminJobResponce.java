package com.jobconnect.dto;

import com.jobconnect.enums.EmploymentType;
import com.jobconnect.enums.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AdminJobResponce {

    private Long id;
    private String title;
    private String companyName;
    private String location;
    private EmploymentType employmentType;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private JobStatus status;
    private LocalDateTime createdAt;

}
