package com.jobconnect.service;

import com.jobconnect.dto.JobRequest;
import com.jobconnect.dto.JobResponce;
import com.jobconnect.entity.*;
import com.jobconnect.enums.EmploymentType;
import com.jobconnect.enums.JobStatus;
import com.jobconnect.enums.UserRole;
import com.jobconnect.exeption.BadRequestException;
import com.jobconnect.exeption.ForbiddenException;
import com.jobconnect.exeption.ResourceNotFoundException;
import com.jobconnect.repository.EmployeersProfileRepository;
import com.jobconnect.repository.JobRepository;
import com.jobconnect.repository.JobSeekerProfileRepository;
import com.jobconnect.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.security.PublicKey;
import java.util.List;

import static org.apache.tomcat.util.http.RequestUtil.normalize;


@Service
public class JobService {
    private  final JobRepository jobRepository;
    private  final UserRepository userRepository;
    private  final EmployeersProfileRepository employeersProfileRepository;

    public  JobService(JobRepository jobRepository,
                       UserRepository userRepository,
                       EmployeersProfileRepository employeersProfileRepository
                       ){
        this.employeersProfileRepository=employeersProfileRepository;
        this.userRepository=userRepository;
        this.jobRepository=jobRepository;

    }

    public JobResponce createJob(JobRequest request,String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));

        if(user.getRole()!= UserRole.EMPLOYER){
            throw  new ForbiddenException("Only employer can post job");

        }
        EmployeerProfile employeerProfile=employeersProfileRepository.findByUserId(user.getId())
                .orElseThrow(()->
                        new ResourceNotFoundException("Employer profile not found"));

        if (request.getMinimumSalary() != null
                && request.getMaximumSalary() != null
                && request.getMinimumSalary()
                .compareTo(request.getMaximumSalary())> 0) {
            throw new BadRequestException( "Minimum salary cannot exceed maximum salary");
        }
        Job job=new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setMinimumSalary(request.getMinimumSalary());
        job.setMaximumSalary(request.getMaximumSalary());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setStatus(JobStatus.OPEN);

        job.setEmployerProfile(employeerProfile);

        Job savedJob=jobRepository.save(job);
        return  new JobResponce(
                savedJob.getId(),
                savedJob.getTitle(),
                savedJob.getDescription(),
                savedJob.getLocation(),
                savedJob.getEmploymentType(),
                savedJob.getMinimumSalary(),
                savedJob.getMaximumSalary(),
                savedJob.getExperienceRequired(),
                savedJob.getStatus(),
                employeerProfile.getCompanyname(),
                savedJob.getCreatedAt()
        );
    }
@Transactional
    public List<JobResponce>getEmployerJobs(String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("user not found"));

        EmployeerProfile employeerProfile=employeersProfileRepository.findByUserId(user.getId())
                .orElseThrow(()-> new ResourceNotFoundException("Employer profile not found"));

        return jobRepository.findByEmployerProfileId(
                employeerProfile.getId(),
                Pageable.unpaged()
                )
                .getContent()
                .stream()
                .map(job->new JobResponce(
                        job.getId(),
                        job.getTitle(),
                        job.getDescription(),
                        job.getLocation(),
                        job.getEmploymentType(),
                        job.getMinimumSalary(),
                        job.getMaximumSalary(),
                        job.getExperienceRequired(),
                        job.getStatus(),
                        employeerProfile.getCompanyname(),
                        job.getCreatedAt()

                ))
                .toList();
    }
@Transactional
    public  JobResponce updateJob(Long jobId, JobRequest request,String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("User Not Found"));

        EmployeerProfile employeerProfile=employeersProfileRepository.findByUserId(user.getId())
                .orElseThrow(()->
                        new ResourceNotFoundException("Employer Profile Not found"));
        Job job=jobRepository.findById(jobId).orElseThrow(()->new RuntimeException("Job Not Fund"));

        if(!job.getEmployerProfile().getId().equals(employeerProfile.getId())){
            throw new ForbiddenException("You are not autherized to udate this job");

        }

        if(request.getMinimumSalary()!=null
        && request.getMaximumSalary()!=null
        &&request.getMinimumSalary().compareTo(request.getMaximumSalary())>0){
            throw new BadRequestException("Minimum salary cannot exceed maximum salary");
        }

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setEmploymentType(request.getEmploymentType());
        job.setMinimumSalary(request.getMinimumSalary());
        job.setMaximumSalary(request.getMaximumSalary());
        job.setExperienceRequired(request.getExperienceRequired());

        Job updatedJob=jobRepository.save(job);
        return  new JobResponce(
                updatedJob.getId(),

                updatedJob.getTitle(),
                updatedJob.getDescription(),
                updatedJob.getLocation(),
                updatedJob.getEmploymentType(),
                updatedJob.getMinimumSalary(),
                updatedJob.getMaximumSalary(),
                updatedJob.getExperienceRequired(),
                updatedJob.getStatus(),
                employeerProfile.getCompanyname(),
                updatedJob.getCreatedAt());

    }
@Transactional
    public JobResponce closeJob(String email,Long jobId){
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

       EmployeerProfile employerProfile =
               employeersProfileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Employer profile not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Job not found"));

        if (!job.getEmployerProfile().getId()
                .equals(employerProfile.getId())) {
            throw new ForbiddenException(
                    "You are not authorized to close this job");
        }
        if(job.getStatus()==JobStatus.CLOSED){
            throw new BadRequestException("Job already closed");
        }
        job.setStatus(JobStatus.CLOSED);
        Job updatedJob=jobRepository.save(job);

        return  new JobResponce(
                updatedJob.getId(),
                updatedJob.getTitle(),
                updatedJob.getDescription(),
                updatedJob.getLocation(),
                updatedJob.getEmploymentType(),
                updatedJob.getMinimumSalary(),
                updatedJob.getMaximumSalary(),
                updatedJob.getExperienceRequired(),
                updatedJob.getStatus(),
                employerProfile.getCompanyname(),
                updatedJob.getCreatedAt()
        );
    }
    @Transactional
    public Page<JobResponce> getAllOpenJob(int page,int size){
        if(page<0||size<1||size>50){
            throw new BadRequestException(
                    "Invalid Pagination value"
            );
        }
        Pageable pageable= PageRequest.of(page,size, Sort.by("createdAt").descending());

        return jobRepository.findByStatus(JobStatus.OPEN,pageable)
                .map(job-> new JobResponce(
                        job.getId(),
                        job.getTitle(),
                        job.getDescription(),
                        job.getLocation(),
                        job.getEmploymentType(),
                        job.getMinimumSalary(),
                        job.getMaximumSalary(),
                        job.getExperienceRequired(),
                        job.getStatus(),
                        job.getEmployerProfile().getCompanyname(),
                        job.getCreatedAt()
                ));


    }
@Transactional
    public Page<JobResponce> searchJobs(String title,String location,int page,int size){
    if(page<0||size<1||size>50){
        throw new BadRequestException(
                "Invalid Pagination value"
        );
    }
        String searchtitle;
        if(title==null){
              searchtitle="";
        }else {
            searchtitle=title;
        }
        String joblocation;
        if(location==null){
            joblocation="";
        }else {
            joblocation=location;
        }
        Pageable pageable=PageRequest.of(
                page,size,Sort.by("createdAt").descending()
        );

        return jobRepository.findByTitleContainingIgnoreCaseAndLocationContainingIgnoreCaseAndStatus(searchtitle,joblocation,JobStatus.OPEN,Pageable.unpaged())
                .map(job -> new JobResponce(
                        job.getId(),
                        job.getTitle(),
                        job.getDescription(),
                        job.getLocation(),
                        job.getEmploymentType(),
                        job.getMinimumSalary(),
                        job.getMaximumSalary(),
                        job.getExperienceRequired(),
                        job.getStatus(),
                        job.getEmployerProfile().getCompanyname(),
                        job.getCreatedAt()

                ));


    }
    @Transactional
    public JobResponce searchJobById(Long jobId){
        Job job=jobRepository.findById(jobId)
                .orElseThrow(()-> new ResourceNotFoundException("Job not found"));

        if(job.getStatus()!=JobStatus.OPEN){
            String message="";
            throw  new BadRequestException("This  Job is no longer available");
        }
        return new JobResponce(
                job.getId(),
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getEmploymentType(),
                job.getMinimumSalary(),
                job.getMaximumSalary(),
                job.getExperienceRequired(),
                job.getStatus(),
                job.getEmployerProfile().getCompanyname(),
                job.getCreatedAt()
        );

    }

    public  Page<JobResponce>advancedSearch(
            String title,
            String location,
            EmploymentType employmentType,
            Double minSalary,
            Double maxSalary,
            Integer experience,
            int page,
            int size
    ){
        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException("Invalid pagination parameters");
        }

        if (minSalary != null && minSalary < 0) {
            throw new BadRequestException("Minimum salary cannot be negative");
        }

        if (maxSalary != null && maxSalary < 0) {
            throw new BadRequestException("Maximum salary cannot be negative");
        }
        if (minSalary != null && maxSalary != null
                && minSalary > maxSalary) {
            throw new BadRequestException(
                    "Minimum salary cannot exceed maximum salary"
            );
        }

        if (experience != null && experience < 0) {
            throw new BadRequestException(
                    "Experience cannot be negative"
            );
        }
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );
        return jobRepository.searchJobs(
                normalize(title),
                normalize(location),
                employmentType,
                minSalary,
                maxSalary,
                experience,
                pageable
        ).map(this::mapToJobResponse);
    }
    private JobResponce mapToJobResponse(Job job) {

        JobResponce response=new JobResponce();

        response.setId(job.getId());
        response.setTitle(job.getTitle());
        response.setLocation(job.getLocation());

        return response;
    }
    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }





}
