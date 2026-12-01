package com.jobconnect.controller;

import com.jobconnect.dto.JobResponce;
import com.jobconnect.enums.EmploymentType;
import com.jobconnect.service.JobService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class PublicJobController {

    private  final JobService jobService;

    public  PublicJobController(JobService jobService){
        this.jobService=jobService;
    }

    @GetMapping
    public ResponseEntity <Page<JobResponce>> getAllOpenjobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10")int size
    ){

        return  ResponseEntity.ok(jobService.getAllOpenJob(page,size));
    }
    @GetMapping("/search")
    public ResponseEntity<Page<JobResponce>>searchJob(
            @RequestParam(required = false)String title,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return ResponseEntity.ok(jobService.searchJobs(title,location,page,size));

    }
    @GetMapping("/{jobId}")
    public  ResponseEntity<JobResponce>searchJobById(@PathVariable Long jobId){
       JobResponce responce=jobService.searchJobById(jobId);
        return ResponseEntity.ok(responce);
    }
    @GetMapping("/advanced-search")
    public ResponseEntity<Page<JobResponce>> advancedSearch(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) EmploymentType employmentType,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,
            @RequestParam(required = false) Integer experience,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<JobResponce> jobs = jobService.advancedSearch(
                title,
                location,
                employmentType,
                minSalary,
                maxSalary,
                experience,
                page,
                size
        );

        return ResponseEntity.ok(jobs);
    }
}
