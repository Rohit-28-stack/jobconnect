package com.jobconnect.controller;


import com.jobconnect.dto.JobRequest;
import com.jobconnect.dto.JobResponce;
import com.jobconnect.repository.SavedJobRepository;
import com.jobconnect.service.SavedJobServive;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobseeker/saved-jobs")
public class SavedJobController {

    private  final SavedJobServive savedJobServive;

    public  SavedJobController(SavedJobServive savedJobServive){
        this.savedJobServive=savedJobServive;
    }

    @PostMapping("{jobId}")
    public ResponseEntity<JobResponce>savedJob(@PathVariable Long jobId, @AuthenticationPrincipal Jwt jwt){
        JobResponce responce=savedJobServive.savejob(jwt.getSubject(), jobId);
        return  ResponseEntity.status(HttpStatus.CREATED).body(responce);

    }
    @GetMapping("")
    public  ResponseEntity<List<JobResponce>> getSavedJobs(@AuthenticationPrincipal Jwt jwt){
        List<JobResponce> savedJobs=savedJobServive.getSavedJobs(jwt.getSubject());
        return ResponseEntity.ok(savedJobs);

    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void>removeSavedJob(@PathVariable Long jobId,
                                              @AuthenticationPrincipal Jwt jwt){
        savedJobServive.removeSavedJob(jobId, jwt.getSubject());
        return  ResponseEntity.noContent().build();
    }
}
