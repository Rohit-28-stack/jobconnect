package com.jobconnect.service;

import com.jobconnect.dto.ApplicationRequest;
import com.jobconnect.dto.ApplicationResponce;
import com.jobconnect.entity.*;
import com.jobconnect.enums.ApplicationStatus;
import com.jobconnect.enums.JobStatus;
import com.jobconnect.enums.UserRole;
import com.jobconnect.exeption.BadRequestException;
import com.jobconnect.exeption.ConflictException;
import com.jobconnect.exeption.ForbiddenException;
import com.jobconnect.exeption.ResourceNotFoundException;
import com.jobconnect.repository.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final EmployeersProfileRepository employeersProfileRepository;
    private  final ResumeStorageService resumeStorageService;
    private  final EmailService emailService;

    public ApplicationService(ApplicationRepository applicationRepository,
                              JobRepository jobRepository,
                              UserRepository userRepository,
                              JobSeekerProfileRepository jobSeekerProfileRepository,
                              EmployeersProfileRepository employeersProfileRepository,
                              ResumeStorageService resumeStorageService,
                              EmailService emailService) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.userRepository = userRepository;
        this.employeersProfileRepository=employeersProfileRepository;
        this.resumeStorageService=resumeStorageService;
        this.emailService=emailService;
    }

    @Transactional
    public ApplicationResponce applyForJob(Long jobId,
                                           ApplicationRequest request,
                                           String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() != UserRole.JOB_SEEKER) {
            throw new ForbiddenException(
                    "Only job seekers can apply for jobs"
            );
        }

        JobSeekerProfile profile = jobSeekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Please create your profile first"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (job.getStatus() != JobStatus.OPEN) {
            throw new BadRequestException("This job is no longer accepting applications");
        }
        boolean alreadyApplied = applicationRepository.existsByJobIdAndJobSeekerProfileId(jobId, profile.getId());
        if (alreadyApplied) {
            throw new ConflictException(
                    "You have already applied for this job");
        }
        Application application = new Application();

        application.setJob(job);
        application.setJobSeekerProfile(profile);
        application.setCoverLetter(request.getCoverLetter());
        application.setStatus(ApplicationStatus.APPLIED);

        Application savedApplication = applicationRepository.save(application);
        User employer =savedApplication
                .getJob()
                .getEmployerProfile()
                .getUser();

        String subject="new Job Application Received";
        String body="""
        Hello %s,

        You have received a new application for your job.

        Job Title: %s

        Candidate Name: %s

        Candidate Email: %s

        Please log in to JobConnect to review the application.

        Regards,
        JobConnect Team
        """.formatted(
                employer.getFullname(),
                savedApplication.getJob().getTitle(),
                savedApplication.getJobSeekerProfile()
                        .getUser().getFullname(),
                savedApplication.getJobSeekerProfile()
                        .getUser().getEmail()
        );
        emailService.sendEmail(employer.getEmail(),subject,body);
        return new ApplicationResponce(
                savedApplication.getId(),
                job.getId(),
                job.getTitle(),
                job.getEmployerProfile().getCompanyname(),
                user.getFullname(),
                user.getEmail(),
                savedApplication.getCoverLetter(),
                savedApplication.getStatus(),
                savedApplication.getAppliedAt()

        );

    }

    @Transactional
    public List<ApplicationResponce> getMyApplications(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        JobSeekerProfile profile = jobSeekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Jobseeker profile not found"));
        return applicationRepository
                .findByJobSeekerProfileId(profile.getId())
                .stream()
                .map(application -> new ApplicationResponce(
                        application.getId(),
                        application.getJob().getId(),
                        application.getJob().getTitle(),
                        application.getJob().getEmployerProfile().getCompanyname(),
                        user.getFullname(),
                        user.getEmail(),
                        application.getCoverLetter(),
                        application.getStatus(),
                        application.getAppliedAt()
                ))
                .toList();


    }

    @Transactional
    public List<ApplicationResponce> viewJobApplications(Long jobId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != UserRole.EMPLOYER) {
            throw new ForbiddenException("Only employer can see applications");
        }

        EmployeerProfile profile = employeersProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("employer profile not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getEmployerProfile().getId().equals(profile.getId())) {
            throw new ForbiddenException("You are not allowed to view these applications");

        }
        return applicationRepository.findByJobId(jobId)
                .stream()
                .map(application -> new ApplicationResponce(
                        application.getId(),
                        job.getId(),
                        job.getTitle(),
                        profile.getCompanyname(),
                        application.getJobSeekerProfile().getUser().getFullname(),
                        application.getJobSeekerProfile().getUser().getEmail(),
                        application.getCoverLetter(),
                        application.getStatus(),
                        application.getAppliedAt()
                ))
                .toList();


    }

    @Transactional
    public ApplicationResponce updateApplicationStatus(
             Long jobId,
             Long applicationId,
             ApplicationStatus newStatus,
             String email
            ){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("user Not found"));

        if(user.getRole()!=UserRole.EMPLOYER){
            throw  new ForbiddenException("Only employers can update application status");
        }

        EmployeerProfile employeerProfile=
                employeersProfileRepository.findByUserId(user.getId())
                        .orElseThrow(()->new ResourceNotFoundException("Employer Profile Not found"));

        Job job=jobRepository.findById(jobId)
                .orElseThrow(()-> new ResourceNotFoundException("Job not found"));

        if(!job.getEmployerProfile().getId().equals(employeerProfile.getId())){
            throw  new ForbiddenException("You are not allowed to update these applications");
        }
        Application application=applicationRepository.findById(applicationId)
                .orElseThrow(()-> new ResourceNotFoundException("Application not found"));

        if(!application.getJob().getId().equals(jobId)){
            throw  new BadRequestException("Application does not belong to this job");
        }

        if(newStatus==ApplicationStatus.APPLIED||
        newStatus==ApplicationStatus.WITHDRAWN){
            throw new BadRequestException("Invalid application status for employer");
        }
        application.setStatus(newStatus);

        Application updatedApplication=applicationRepository.save(application);

        User candidate=updatedApplication.getJobSeekerProfile().getUser();
        String subject="Your job application status has changed";
        String body= """
                Hello %s
                Your application status has been updated.
                
                        Job Title: %s
                
                        Company: %s
                
                        New Application Status: %s
                
                        Please log in to JobConnect to view your application.
                
                        Regards,
                        JobConnect Team
                """.formatted(
                candidate.getFullname(),
                updatedApplication.getJob().getTitle(),
                updatedApplication.getJob()
                        .getEmployerProfile().getCompanyname(),
                newStatus.name());
        emailService.sendEmail(
                candidate.getEmail(),
                subject,
                body
        );

        return new ApplicationResponce(
                updatedApplication.getId(),
                job.getId(),
                job.getTitle(),
                employeerProfile.getCompanyname(),
                candidate.getFullname(),
                candidate.getEmail(),
                updatedApplication.getCoverLetter(),
                updatedApplication.getStatus(),
                updatedApplication.getAppliedAt()
        );



    }

    @Transactional
    public  ApplicationResponce withgeawAppli(String email,Long applicationId){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("User Not found"));

        if(user.getRole()!=UserRole.JOB_SEEKER){
            throw  new ForbiddenException("Only Job seeker can withdraw application");
        }
        JobSeekerProfile profile=jobSeekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(()->new ResourceNotFoundException("Jobseeker profile not found"));

        Application application=applicationRepository.findByIdAndJobSeekerProfileId(applicationId,profile.getId())
                .orElseThrow(()->new ResourceNotFoundException("Application not found"));

        if(application.getStatus()==ApplicationStatus.HIRED ||
        application.getStatus()==ApplicationStatus.REJECTED ||
                application.getStatus()==ApplicationStatus.WITHDRAWN){
            throw  new BadRequestException("this application cannot be withdrawn");
        }
        application.setStatus(ApplicationStatus.WITHDRAWN);

        Application updatedApplication=
                applicationRepository.save(application);

        Job job=updatedApplication.getJob();

        return  new ApplicationResponce(
                updatedApplication.getId(),
                job.getId(),
                job.getTitle(),
                job.getEmployerProfile().getCompanyname(),
                user.getFullname(),
                user.getEmail(),
                updatedApplication.getCoverLetter(),
                updatedApplication.getStatus(),
                updatedApplication.getAppliedAt()

        );
    }

    @Transactional
    public Resource downloadApplicantResume(String email,Long jobId,Long ApplicationId){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("user not found"));

        if(user.getRole()!=UserRole.EMPLOYER){
            throw new ForbiddenException("Only employers can download resume");
        }
        Job job=jobRepository.findById(jobId)
                .orElseThrow(()->new ResourceNotFoundException("Job not found"));
        EmployeerProfile empProfile=employeersProfileRepository.findByUserId(user.getId())
                .orElseThrow(()-> new ResourceNotFoundException("Employer profile not found"));

        if(!job.getEmployerProfile().getId().equals(empProfile.getId())){
            throw new ForbiddenException(
                    "You cannot access applications for this job");
        }
        Application application =
                applicationRepository.findById(ApplicationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Application not found"));
        if(!application.getJob().getId().equals(jobId)){
            throw new BadRequestException(
                    "Application does not belong to this job");
        }
        JobSeekerProfile candidate=application.getJobSeekerProfile();
        if(candidate.getResumeUrl()==null || candidate.getResumeUrl().isBlank()){
            throw new ResourceNotFoundException(
                    "Candidate has not uploaded a resume");
        }
        return  resumeStorageService.loadresume(candidate.getResumeUrl());

    }
}
