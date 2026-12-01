package com.jobconnect.service;

import com.jobconnect.dto.JobResponce;
import com.jobconnect.entity.Job;
import com.jobconnect.entity.JobSeekerProfile;
import com.jobconnect.entity.SavedJob;
import com.jobconnect.entity.User;
import com.jobconnect.enums.JobStatus;
import com.jobconnect.enums.UserRole;
import com.jobconnect.exeption.BadRequestException;
import com.jobconnect.exeption.ConflictException;
import com.jobconnect.exeption.ForbiddenException;
import com.jobconnect.exeption.ResourceNotFoundException;
import com.jobconnect.repository.JobRepository;
import com.jobconnect.repository.JobSeekerProfileRepository;
import com.jobconnect.repository.SavedJobRepository;
import com.jobconnect.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SavedJobServive {
    private  final SavedJobRepository savedJobRepository;
    private  final UserRepository userRepository;
    private  final JobRepository jobRepository;
    private  final JobSeekerProfileRepository jobSeekerProfileRepository;
    public SavedJobServive(SavedJobRepository savedJobRepository,UserRepository userRepository,JobRepository jobRepository,
                           JobSeekerProfileRepository jobSeekerProfileRepository){
        this.savedJobRepository=savedJobRepository;
        this.userRepository=userRepository;
        this.jobRepository=jobRepository;
        this.jobSeekerProfileRepository=jobSeekerProfileRepository;
    }
    public JobResponce savejob(String email,Long jobId){
        User user= userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("user Noty found"));

        if(user.getRole()!= UserRole.JOB_SEEKER){
            throw  new ForbiddenException("only jobseekers can save jobs");
        }
        Job job=jobRepository.findById(jobId)
                .orElseThrow(()->new ResourceNotFoundException("Job not found"));

        JobSeekerProfile profile=jobSeekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(()->new ResourceNotFoundException("Profile not found"));

        if(job.getStatus()!= JobStatus.OPEN){
            throw new BadRequestException("job is not open");
        }
        if(savedJobRepository.existsByJobIdAndJobSeekerProfileId(jobId,profile.getId())){
            throw new ConflictException("u already saved this job");
        }

        SavedJob savedJob=new SavedJob();
        savedJob.setJob(job);
        savedJob.setJobSeekerProfile(profile);
        savedJobRepository.save(savedJob);
        return  mapToResponse(job);

    }

    public List<JobResponce>getSavedJobs(String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("User not found"));

        if(user.getRole()!= UserRole.JOB_SEEKER){
            throw  new ForbiddenException("only jobseekers can view saved jobs");
        }
        JobSeekerProfile profile=jobSeekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(()->new ResourceNotFoundException("Profile not found"));

        return savedJobRepository
                .findByJobSeekerProfileIdOrderBySavedAtDesc(profile.getId())
                .stream()
                .map(savedJob -> mapToResponse(savedJob.getJob()))
                .toList();



    }

    @Transactional
    public  void removeSavedJob(Long jobId,String email){
        User user= userRepository.findByEmail(email)
                .orElseThrow(()->new  ResourceNotFoundException("User Not found"));

        if(user.getRole()!=UserRole.JOB_SEEKER){
            throw  new ResourceNotFoundException("Only job seekers cam remove th jobs");
        }
        JobSeekerProfile profile=jobSeekerProfileRepository.findByUserId(user.getId())
                .orElseThrow(()-> new ResourceNotFoundException("Job seeker profile not found"));


        SavedJob savedJob=savedJobRepository.findByJobIdAndJobSeekerProfileId(jobId,profile.getId())
                .orElseThrow(()-> new ResourceNotFoundException("saved jobs not found"));
        savedJobRepository.delete(savedJob);
    }

    private JobResponce mapToResponse(Job job) {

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

}
