package com.jobconnect.repository;

import com.jobconnect.entity.Application;
import com.jobconnect.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application,Long> {

    boolean existsByJobIdAndJobSeekerProfileId(
            Long jobId,
            Long jobSeekerProfileId
    );

    List<Application> findByJobSeekerProfileId(Long profileId);

    List<Application> findByJobId(Long jobId);
//
//    // Find applications by status
//    List<Application> findByJobIdAndStatus(
//            Long jobId,
//            ApplicationStatus status
//    );
//

    Optional<Application> findByIdAndJobSeekerProfileId(
            Long applicationId,
            Long profileId
    );
}
