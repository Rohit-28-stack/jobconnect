package com.jobconnect.service;

import com.jobconnect.dto.EmployeerProfileResponse;
import com.jobconnect.dto.EmployerProfileRequest;
import com.jobconnect.entity.EmployeerProfile;
import com.jobconnect.entity.User;
import com.jobconnect.enums.UserRole;
import com.jobconnect.exeption.ForbiddenException;
import com.jobconnect.exeption.ResourceNotFoundException;
import com.jobconnect.repository.EmployeersProfileRepository;
import com.jobconnect.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class EmployeerProfileService {
    private  final EmployeersProfileRepository employeersProfileRepository;
    private  final UserRepository userRepository ;

    public EmployeerProfileService(EmployeersProfileRepository employeersProfileRepository,
                                   UserRepository userRepository){
        this.employeersProfileRepository=employeersProfileRepository;
        this.userRepository=userRepository;
    }

    public String createProfile(EmployerProfileRequest request, String email){
        User user=userRepository.findByEmail(email).orElseThrow(()->
                new ResourceNotFoundException("User Not Found"));
        if(user.getRole()!= UserRole.EMPLOYER){
            throw  new ForbiddenException(
                    "Only employeers can create company profile"
            );
        }
        EmployeerProfile profile=new EmployeerProfile();
        profile.setCompanyname(request.getCompanyname());
        profile.setLocation(request.getLocation());
        profile.setDescription(request.getDescription());
        profile.setWebsite(request.getWebsite());

        profile.setUser(user);

        employeersProfileRepository.save(profile);
        return "Employer Profile created successfully";


    }

    public EmployeerProfileResponse getProfile(String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User Not Found"));

        EmployeerProfile profile=employeersProfileRepository
                .findByUserId(user.getId())
                .orElseThrow(()->
                        new ResourceNotFoundException("Employer profile notfound"));

        return new EmployeerProfileResponse(
                profile.getId(),
                profile.getCompanyname(),
                profile.getWebsite(),
                profile.getDescription(),
                profile.getLocation()

        );
    }

    public  EmployeerProfileResponse updateProfile( EmployerProfileRequest request, String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("User Not found"));

        EmployeerProfile profile=employeersProfileRepository.findByUserId(user.getId())
                .orElseThrow(()->new ResourceNotFoundException("Employeer Profie Not Found"));
        profile.setCompanyname(request.getCompanyname());
        profile.setWebsite(request.getWebsite());
        profile.setLocation(request.getLocation());
        profile.setDescription(request.getDescription());

        EmployeerProfile updatedProfile=
                employeersProfileRepository.save(profile);

        return new EmployeerProfileResponse(
                updatedProfile.getId(),
                updatedProfile.getCompanyname(),
                updatedProfile.getWebsite(),
                updatedProfile.getLocation(),
                updatedProfile.getDescription()
        );

    }


}
