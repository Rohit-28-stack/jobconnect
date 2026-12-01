package com.jobconnect.repository;

import com.jobconnect.entity.EmployeerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeersProfileRepository extends JpaRepository<EmployeerProfile,Long> {
 Optional<EmployeerProfile> findByUserId(Long userId);
//
//    boolean existsByUserId(Long userId);
}
