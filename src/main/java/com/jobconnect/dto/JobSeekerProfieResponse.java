package com.jobconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JobSeekerProfieResponse {
    private  Long id;
    private  String fullname;
    private String email;
    private String phone;
    private String location;
    private String headline;
    private String summary;
    private String resumeUrl;
}
