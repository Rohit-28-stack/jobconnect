package com.jobconnect.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "employeer_profile")
@Getter
@Setter
public class EmployeerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;
    @Column(nullable = false)
    private  String companyname;
    @Column(nullable = false)
    private String website;
    @Column(nullable = false)
    private  String location;
    @Column(length = 100)
    private  String description;
    @OneToOne
    @JoinColumn(name = "user_id",nullable = false,unique = true)
    private  User user;
    private LocalDateTime createdAt;
    @PrePersist
    private  void onCreate(){
        createdAt=LocalDateTime.now();
    }

}
