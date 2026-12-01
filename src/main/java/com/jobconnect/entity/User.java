package com.jobconnect.entity;

import com.jobconnect.enums.UserRole;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.annotation.EnumNaming;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String fullname;
    @Column(nullable = false,unique = true)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private  Boolean enable=true;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role=UserRole.JOB_SEEKER;
    @Column(nullable = false)
    private boolean emailVerified = true;
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate(){
        createdAt=LocalDateTime.now();
    }

}
