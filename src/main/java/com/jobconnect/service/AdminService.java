package com.jobconnect.service;

import com.jobconnect.dto.AdminDashboardResponse;
import com.jobconnect.dto.AdminJobResponce;
import com.jobconnect.dto.AdminuserResponce;
import com.jobconnect.entity.Job;
import com.jobconnect.entity.User;
import com.jobconnect.enums.JobStatus;
import com.jobconnect.enums.UserRole;
import com.jobconnect.exeption.BadRequestException;
import com.jobconnect.exeption.ResourceNotFoundException;
import com.jobconnect.repository.ApplicationRepository;
import com.jobconnect.repository.JobRepository;
import com.jobconnect.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private  final UserRepository userRepository;
    private  final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    public AdminService(UserRepository userRepository,
                        JobRepository jobRepository,
                        ApplicationRepository applicationRepository){
        this.userRepository=userRepository;
        this.jobRepository=jobRepository;
        this.applicationRepository=applicationRepository;
    }
    @Transactional
    public AdminDashboardResponse getDashboardStatistics(){
        long totalUsers=userRepository.count();
        long totalJobSeekers=userRepository.countByRole(UserRole.JOB_SEEKER);

        long totallEmployers=userRepository.countByRole(UserRole.EMPLOYER);
        long totaljobs=jobRepository.count();
        long totalOpenJobs=jobRepository.countByStatus(JobStatus.OPEN);
        long totalApplication=applicationRepository.count();
        return  new AdminDashboardResponse(
                totalUsers,totalJobSeekers,totallEmployers,totaljobs,totalOpenJobs,totalApplication
        );
    }
    @Transactional
    public Page<AdminuserResponce>getAllUsers(int page,int size){
        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException(
                    "Page must be >= 0 and size must be between 1 and 50"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );
        return  userRepository.findAll(pageable)
                .map(user-> new AdminuserResponce(
                        user.getId(),
                        user.getFullname(),
                        user.getEmail(),
                        user.getRole(),
                        user.getEnable(),
                        user.getCreatedAt()
                ));
    }
    @Transactional
    public  AdminuserResponce updateUserStatus(Long userId,boolean enabled,String email){
        User admin  =userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("Admin not found"));

        if (admin.getId().equals(userId)){
            throw  new RuntimeException("You cannot change your status");
        }
        User user=userRepository.findById(userId)
                .orElseThrow(()->new ResourceNotFoundException("User Not found"));

        user.setEnable(enabled);
        User updateduser=userRepository.save(user);
        return new AdminuserResponce(
                updateduser.getId(),
                updateduser.getFullname(),
                updateduser.getEmail(),
                updateduser.getRole(),
                updateduser.getEnable(),
                updateduser.getCreatedAt()

        );
    }

    @Transactional
    public  Page<AdminJobResponce>getllJobs(int page,int size){
        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException(
                    "Page must be >= 0 and size must be between 1 and 50"
            );
        }
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );
        return jobRepository.findAll(pageable)
                .map(job -> new AdminJobResponce(
                        job.getId(),
                        job.getTitle(),
                        job.getEmployerProfile().getCompanyname(),
                        job.getLocation(),
                        job.getEmploymentType(),
                        job.getMinimumSalary() ,
                        job.getMaximumSalary(),
                        job.getStatus(),
                        job.getCreatedAt()
                ));

    }

    @Transactional
    public  void deleteJob(Long jobId){
        Job job=jobRepository.findById(jobId)
                .orElseThrow(()->new ResourceNotFoundException(
                        "Job not found"
                ));
        jobRepository.delete(job);

    }

}
