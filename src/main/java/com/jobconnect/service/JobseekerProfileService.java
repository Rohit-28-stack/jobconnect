package com.jobconnect.service;

import com.jobconnect.dto.JobSeekerProfieResponse;
import com.jobconnect.dto.JobSeekerProfileRequest;
import com.jobconnect.entity.JobSeekerProfile;
import com.jobconnect.entity.User;
import com.jobconnect.enums.UserRole;
import com.jobconnect.exeption.ConflictException;
import com.jobconnect.exeption.ForbiddenException;
import com.jobconnect.exeption.ResourceNotFoundException;
import com.jobconnect.repository.JobSeekerProfileRepository;
import com.jobconnect.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class JobseekerProfileService {

    private  final JobSeekerProfileRepository jobSeekerProfileRepository;
    private  final UserRepository userRepository;
    private final ResumeStorageService resumeStorageService;
    private  final  EmailVerificationService emailVerificationService;

    public JobseekerProfileService(JobSeekerProfileRepository jobSeekerProfileRepository,UserRepository userRepository,
                                   ResumeStorageService resumeStorageService,EmailVerificationService emailVerificationService){
        this.jobSeekerProfileRepository=jobSeekerProfileRepository;
        this.userRepository=userRepository;
        this.resumeStorageService=resumeStorageService;
        this.emailVerificationService=emailVerificationService;

    }
    @Transactional
    public JobSeekerProfieResponse createProfile(String email, JobSeekerProfileRequest request){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("User Not Found"));

        if(user.getRole()!= UserRole.JOB_SEEKER){
            throw  new ForbiddenException( "Only job seekers can create this profile");


        }
        if(jobSeekerProfileRepository.existsByUserId(user.getId())){
            throw new ConflictException("Job seeker profile already exists");
        }
        JobSeekerProfile profile=new JobSeekerProfile();
        profile.setPhone(request.getPhone());
        profile.setLocation(request.getLocation());
        profile.setHeadline(request.getHeadline());
        profile.setSummary(request.getSummary());
        profile.setResumeUrl(request.getResumeUrl());

        profile.setUser(user);
        user.setEmailVerified(false);
       JobSeekerProfile saveprofile=jobSeekerProfileRepository.save(profile);
        User savedUser = userRepository.save(user);

        emailVerificationService.generateVerification(savedUser);

       return new JobSeekerProfieResponse(
               saveprofile.getId(),
               user.getFullname(),
               user.getEmail(),
               saveprofile.getPhone(),
               saveprofile.getLocation(),
               saveprofile.getHeadline(),
               saveprofile.getSummary(),
               saveprofile.getResumeUrl()
       );


    }

    @Transactional
    public JobSeekerProfieResponse getProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        JobSeekerProfile profile =
                jobSeekerProfileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Profile not found"));

        return new JobSeekerProfieResponse(
                profile.getId(),
                user.getFullname(),
                user.getEmail(),
                profile.getPhone(),
                profile.getLocation(),
                profile.getHeadline(),
                profile.getSummary(),
                profile.getResumeUrl()
        );
    }

    @Transactional
    public JobSeekerProfieResponse updateProfile(
            JobSeekerProfileRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        JobSeekerProfile profile =
               jobSeekerProfileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Profile not found"));

        profile.setPhone(request.getPhone());
        profile.setLocation(request.getLocation());
        profile.setHeadline(request.getHeadline());
        profile.setSummary(request.getSummary());

        JobSeekerProfile updatedProfile =
                jobSeekerProfileRepository.save(profile);
        return new JobSeekerProfieResponse(
                updatedProfile.getId(),
                user.getFullname(),
                user.getEmail(),
                updatedProfile.getPhone(),
                updatedProfile.getLocation(),
                updatedProfile.getHeadline(),
                updatedProfile.getSummary(),
                updatedProfile.getResumeUrl()
        );
    }

    @Transactional
    public JobSeekerProfieResponse uploadResume(MultipartFile file,String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("user not found"));
        if (user.getRole() != UserRole.JOB_SEEKER) {
            throw new ForbiddenException(
                    "Only job seekers can upload resumes");
        }
        JobSeekerProfile profile =
                jobSeekerProfileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Job seeker profile not found"));

        String oldFilename=profile.getResumeUrl();
        String newFilename=resumeStorageService.storeResume(file);
        profile.setResumeUrl(newFilename);
        JobSeekerProfile savedProfile=jobSeekerProfileRepository.save(profile);
        if(oldFilename!=null &&!oldFilename.isBlank()){
            resumeStorageService.deleteresume(oldFilename);
        }


        String filename=resumeStorageService.storeResume(file);
        profile.setResumeUrl(filename);
        JobSeekerProfile savedprofile=jobSeekerProfileRepository.save(profile);
        return new JobSeekerProfieResponse(
                savedprofile.getId(),
                user.getFullname(),
                user.getEmail(),
                savedprofile.getPhone(),
                savedprofile.getLocation(),
                savedprofile.getHeadline(),
                savedprofile.getSummary(),
                savedprofile.getResumeUrl()
        );
    }

    @Transactional
    public Resource downloadResume(String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("user not found"));
        if (user.getRole() != UserRole.JOB_SEEKER) {
            throw new ForbiddenException(
                    "Only job seekers can upload resumes");
        }
        JobSeekerProfile profile =
                jobSeekerProfileRepository.findByUserId(user.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Job seeker profile not found"));
        if (profile.getResumeUrl() == null ||
                profile.getResumeUrl().isBlank()) {

            throw new ResourceNotFoundException(
                    "Please upload your resume first");

    }
        return resumeStorageService.loadresume(profile.getResumeUrl());

}}
