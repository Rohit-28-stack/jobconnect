package com.jobconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AdminDashboardResponse {
    private long totalUsers;
    private long totalJobSeekers;

    private long totalEmployers;

    private long totalJobs;

    private long openJobs;

    private long totalApplications;
}
