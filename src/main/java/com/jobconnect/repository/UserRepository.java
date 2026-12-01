package com.jobconnect.repository;

import com.jobconnect.entity.User;
import com.jobconnect.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    boolean existsByEmail(String email);
    Optional<User>findByEmail(String email);

    long countByRole(UserRole role);

}
