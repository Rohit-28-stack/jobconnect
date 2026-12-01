package com.jobconnect.controller;

import com.jobconnect.dto.ApplicationRequest;
import com.jobconnect.dto.ApplicationResponce;
import com.jobconnect.entity.Application;
import com.jobconnect.repository.ApplicationRepository;
import com.jobconnect.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobseeker/applications")
public class ApplicationController {

    private  final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService){
        this.applicationService=applicationService;
    }

    @PostMapping("/{jobId}")
    public ResponseEntity<ApplicationResponce>applyForJob(
            @PathVariable Long jobId,
            @Valid @RequestBody ApplicationRequest request,
            @AuthenticationPrincipal Jwt jwt
            ){
        String email=jwt.getSubject();

        ApplicationResponce responce=applicationService.applyForJob(jobId,request,email);
        return  ResponseEntity.status(HttpStatus.CREATED).body(responce);
    }
    @GetMapping
    public ResponseEntity<List<ApplicationResponce>>getMyApplications(@AuthenticationPrincipal Jwt jwt){
        String email=jwt.getSubject();
        List<ApplicationResponce>application=applicationService.getMyApplications(email);
        return ResponseEntity.ok(application);
    }
    @PatchMapping("{applicationId}/withdraw")
    public  ResponseEntity<ApplicationResponce>withdrawApplication(@PathVariable Long applicationId,
                                                                   @AuthenticationPrincipal Jwt jwt){
        String email=jwt.getSubject();

        ApplicationResponce responce=applicationService.withgeawAppli(email,applicationId);
        return  ResponseEntity.ok(responce);

    }

}
