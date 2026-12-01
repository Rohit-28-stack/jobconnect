package com.jobconnect.service;


import com.jobconnect.dto.LoginRequest;
import com.jobconnect.dto.LoginResponce;
import com.jobconnect.dto.RegisterRequest;
import com.jobconnect.entity.User;
import com.jobconnect.enums.UserRole;
import com.jobconnect.exeption.BadRequestException;
import com.jobconnect.exeption.ConflictException;
import com.jobconnect.exeption.ForbiddenException;
import com.jobconnect.repository.UserRepository;
import com.jobconnect.security.JwtService;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private  final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private  final JwtService jwtService;
    private  final EmailVerificationService emailVerificationService;



    public  AuthService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        JwtService jwtService,EmailVerificationService emailVerificationService)   {
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
        this.jwtService=jwtService;
        this.emailVerificationService= emailVerificationService;
    }
    public String register(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw new ConflictException("Email already registered");
        }
        User user=new User();
        user.setFullname(request.getFullname());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setRole(UserRole.EMPLOYER);
        user.setEmailVerified(false);
        userRepository.save(user);

        User saveduser=userRepository.save(user);

        emailVerificationService.generateVerification(saveduser);
        return "User Registered succesfully";
    }

    public LoginResponce login(LoginRequest request){
        User user=userRepository.findByEmail(request.getEmail())
                .orElseThrow(()->
                    new BadRequestException("Invaid email or password"));
        boolean passwordMatch=passwordEncoder.matches(
                request.getPassword(),user.getPassword()
        );
        if(!passwordMatch){
            throw  new BadRequestException("Invalid Email or Password");
        }
        if (!user.isEmailVerified()) {
            throw new ForbiddenException(
                    "Please verify your email before logging in."
            );
        }
        if (!user.getEnable()) {
            throw new ForbiddenException(
                    "Your account is disabled. Please contact support."
            );
        }
        String token=jwtService.generateToken(user.getEmail(),user.getRole().name());
        return  new LoginResponce("Login succesful",
                user.getEmail(),token,"Bearer");

    }

    public String registerEmployer(RegisterRequest request){
        if(userRepository.existsByEmail(request.getEmail())){
            throw  new ConflictException("Email already register");
        }
        User user=new User();
        user.setFullname(request.getFullname());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.EMPLOYER);
        userRepository.save(user);

        return "Employer register succesfully";


    }


}
