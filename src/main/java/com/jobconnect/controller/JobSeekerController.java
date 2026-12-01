package com.jobconnect.controller;

import com.jobconnect.dto.JobSeekerProfieResponse;
import com.jobconnect.dto.JobSeekerProfileRequest;
import com.jobconnect.dto.UsersProfileResponce;
import com.jobconnect.repository.UserRepository;
import com.jobconnect.service.JobseekerProfileService;
import com.jobconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/jobseeker")
public class JobSeekerController {

    private  final UserService userService;
    private  final UserRepository userRepository;
    private  final JobseekerProfileService jobseekerProfileService;

    public JobSeekerController (UserRepository userRepository,
                                UserService userService, JobseekerProfileService jobseekerProfileService){
        this.userRepository=userRepository;
        this.userService=userService;
        this.jobseekerProfileService=jobseekerProfileService;

    }
    @GetMapping("/dashboard")

    public  String jobSeekerDashboard(){
        return "Welcome to Job seeker Dashboard";
    }


    @PostMapping("/profile")
    public  ResponseEntity<JobSeekerProfieResponse>createProfile(@Valid @RequestBody JobSeekerProfileRequest request,@AuthenticationPrincipal Jwt jwt){
        String email=jwt.getSubject();
        JobSeekerProfieResponse response=jobseekerProfileService.createProfile(email,request);
        return  ResponseEntity.ok(response);
    }
    @GetMapping("/profile")
    public ResponseEntity< JobSeekerProfieResponse> getProfile(@AuthenticationPrincipal Jwt jwt){
        String email=jwt.getSubject();
        JobSeekerProfieResponse response=jobseekerProfileService.getProfile(email);
        return ResponseEntity.ok(response);
    }
    @PutMapping("/profile")
    public ResponseEntity<JobSeekerProfieResponse>updateProfile(@Valid @RequestBody JobSeekerProfileRequest request,@AuthenticationPrincipal Jwt jwt){

        String email=jwt.getSubject();
        JobSeekerProfieResponse response=jobseekerProfileService.updateProfile(request,email);
        return  ResponseEntity.ok(response);
    }
    @PostMapping(
            value = "/profile/resume",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<JobSeekerProfieResponse>uploadresume(
                                                               @RequestParam("file")MultipartFile file,@AuthenticationPrincipal Jwt jwt){
        JobSeekerProfieResponse response =
                jobseekerProfileService.uploadResume(
                        file,
                        jwt.getSubject()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping()
    public  ResponseEntity<JobSeekerProfieResponse>uploadResume(  @RequestParam("file") MultipartFile file,
                                                                  @AuthenticationPrincipal Jwt jwt){
        JobSeekerProfieResponse response=jobseekerProfileService.uploadResume(file,jwt.getSubject());
        return ResponseEntity.ok(response);
    }
    @GetMapping("/profile/resume")
    public ResponseEntity<Resource> downloadResume(
            @AuthenticationPrincipal Jwt jwt) {

        Resource resume =
                jobseekerProfileService.downloadResume(jwt.getSubject());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(resume.getFilename())
                                .build()
                                .toString()
                )
                .body(resume);
    }
}
