package com.jobconnect.service;

import com.jobconnect.controller.JobSeekerController;
import com.jobconnect.dto.UsersProfileResponce;
import com.jobconnect.entity.User;
import com.jobconnect.exeption.ResourceNotFoundException;
import com.jobconnect.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    public UsersProfileResponce getProfile(String email ){
        User user= userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("User Not found"));
        return  new UsersProfileResponce(
                user.getId(),
                user.getFullname(),
                user.getEmail(),
                user.getRole().name()
        );


    }
}
