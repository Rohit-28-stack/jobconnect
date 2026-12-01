package com.jobconnect.repository;

import com.jobconnect.entity.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedJobRepository extends JpaRepository<SavedJob,Long> {
    boolean existsByJobIdAndJobSeekerProfileId(
            Long jobId,
            Long profileId
    );

    List<SavedJob> findByJobSeekerProfileIdOrderBySavedAtDesc(
            Long profileId
    );

    Optional<SavedJob> findByJobIdAndJobSeekerProfileId(
            Long jobId,
            Long profileId
    );
}
