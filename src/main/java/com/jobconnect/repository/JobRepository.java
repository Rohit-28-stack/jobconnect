package com.jobconnect.repository;



import com.jobconnect.entity.Job;
import com.jobconnect.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.jobconnect.enums.EmploymentType;


@Repository
public interface JobRepository extends JpaRepository<Job,Long> {

    Page<Job> findByStatus(JobStatus status, Pageable pageable);


    Page<Job> findByTitleContainingIgnoreCaseAndLocationContainingIgnoreCaseAndStatus(
            String title,
            String location,
            JobStatus status,
            Pageable pageable
    );

//    // Find jobs by title
//    Page<Job> findByTitleContainingIgnoreCaseAndStatus(
//            String title,
//            JobStatus status,
//            Pageable pageable
//    );

    Page<Job> findByEmployerProfileId(
            Long employerProfileId,
            Pageable pageable
    );
    long countByStatus(JobStatus status);

    @Query("""
    SELECT j FROM Job j
    WHERE j.status = com.jobconnect.enums.JobStatus.OPEN
    AND (:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%')))
    AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
    AND (:employmentType IS NULL OR j.employmentType = :employmentType)
    AND (:minSalary IS NULL OR j.maximumSalary >= :minSalary)
    AND (:maxSalary IS NULL OR j.minimumSalary <= :maxSalary)
    AND (:experience IS NULL OR j.experienceRequired <= :experience)
    """)
    Page<Job> searchJobs(
            @Param("title") String title,
            @Param("location") String location,
            @Param("employmentType") EmploymentType employmentType,
            @Param("minSalary") Double minSalary,
            @Param("maxSalary") Double maxSalary,
            @Param("experience") Integer experience,
            Pageable pageable
    );
}
