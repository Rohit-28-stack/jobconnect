package com.jobconnect.controller;


import com.jobconnect.dto.*;
import com.jobconnect.enums.ApplicationStatus;
import com.jobconnect.repository.EmployeersProfileRepository;
import com.jobconnect.service.ApplicationService;
import com.jobconnect.service.EmployeerProfileService;
import com.jobconnect.service.JobService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.parameters.P;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employer")
public class EmployerController {
   private  final EmployeersProfileRepository employeersProfileRepository;
   private final EmployeerProfileService employeerProfileService;
    private final JobService jobService;
    private  final ApplicationService applicationService;


    public  EmployerController(EmployeersProfileRepository employeersProfileRepository,
                              EmployeerProfileService employeerProfileService, JobService jobService,ApplicationService applicationService){
       this.employeerProfileService=employeerProfileService;
       this.employeersProfileRepository=employeersProfileRepository;
        this.jobService = jobService;
        this.applicationService=applicationService;
    }
   @GetMapping("/dashboard")
    public  String employerdashboard(){
       return "Welcome to Employer Dashboard";
   }
   @PostMapping("/profile")
    public ResponseEntity<String>createProfile(
           @Valid @RequestBody EmployerProfileRequest employerProfileRequest,
           @AuthenticationPrincipal Jwt jwt
           ){
       String email=jwt.getSubject();
       String responce=employeerProfileService.createProfile(employerProfileRequest,email);
       return  ResponseEntity.status(HttpStatus.CREATED).body(responce);
   }
   @GetMapping("/profile")
    public ResponseEntity<EmployeerProfileResponse>getProfile(@AuthenticationPrincipal Jwt jwt){
       String email=jwt.getSubject();
      EmployeerProfileResponse response=employeerProfileService.getProfile(email);
      return ResponseEntity.ok(response);

   }
   @PutMapping("/update")
    public ResponseEntity<EmployeerProfileResponse>updateProfile(@Valid @RequestBody EmployerProfileRequest request,
                                                                 @AuthenticationPrincipal Jwt jwt){
       String email=jwt.getSubject();
       EmployeerProfileResponse response=employeerProfileService.updateProfile(request,email);
       return ResponseEntity.ok(response);
   }
   @PostMapping("/jobs")
    public ResponseEntity<JobResponce>createJob(
           @Valid @RequestBody JobRequest request,
           @AuthenticationPrincipal Jwt jwt
           ){
       String email=jwt.getSubject();

       JobResponce responce=jobService.createJob(request,email);
       return ResponseEntity.status(HttpStatus.CREATED).body(responce);
   }
   @GetMapping("/jobs")
    public  ResponseEntity<List<JobResponce>>getEmployerJobs(@AuthenticationPrincipal Jwt jwt){
        String email=jwt.getSubject();
        return ResponseEntity.ok(
                jobService.getEmployerJobs(email)
        );
   }
   @PutMapping("/jobs/{jobId}")
    public ResponseEntity<JobResponce>updateJob(@PathVariable Long jobId,
            @Valid @RequestBody JobRequest request,
                                                @AuthenticationPrincipal Jwt jwt){
        String email=jwt.getSubject();
        JobResponce responce=jobService.updateJob(jobId,request,email);
        return ResponseEntity.ok(responce);
   }
   @PatchMapping("/jobs/{jobId}/close")
    public ResponseEntity<JobResponce>closeJob(@PathVariable Long jobId,
                                               @AuthenticationPrincipal Jwt jwt){
        String email=jwt.getSubject();
        JobResponce responce=jobService.closeJob(email,jobId);
        return  ResponseEntity.ok(responce);
   }
    @GetMapping("/jobs/{jobId}/applications")
    public ResponseEntity<List<ApplicationResponce>>getApplication(
            @PathVariable Long jobId,
            @AuthenticationPrincipal Jwt jwt
    ){
        String email= jwt.getSubject();
        List<ApplicationResponce>application=
                applicationService.viewJobApplications(jobId,email);
        return  ResponseEntity.ok(application);
    }
    @PatchMapping("/jobs/{jobId}/applications/{applicationId}/status")
    public  ResponseEntity<ApplicationResponce>updateApplicationStatus(
            @PathVariable Long jobId,
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationStatusRequest request,
            @AuthenticationPrincipal Jwt jwt
            ){
        ApplicationResponce responce=
                applicationService.updateApplicationStatus(
                        jobId,
                        applicationId,
                        request.getStatus(),
                        jwt.getSubject()

                );
        return  ResponseEntity.ok(responce);

}
    @GetMapping("/jobs/{jobId}/applications/{applicationId}/resume")
    public ResponseEntity<Resource>downloadApplicantResume(@PathVariable Long jobId,
                                                           @PathVariable Long applicationId,
                                                           @AuthenticationPrincipal Jwt jwt){
        Resource resume=applicationService.downloadApplicantResume(jwt.getSubject(),jobId,applicationId);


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
