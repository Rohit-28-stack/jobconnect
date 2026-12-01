package com.jobconnect.dto;

import com.jobconnect.enums.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ApplicationResponce {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String candidateName;
    private String candidateEmail;
    private String coverLetter;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
}
