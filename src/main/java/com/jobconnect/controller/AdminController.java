package com.jobconnect.controller;


import com.jobconnect.dto.AdminDashboardResponse;
import com.jobconnect.dto.AdminJobResponce;
import com.jobconnect.dto.AdminuserResponce;
import com.jobconnect.dto.UpdateUserStatusrequest;
import com.jobconnect.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private  final AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse>getDashboard(){
        AdminDashboardResponse response=adminService.getDashboardStatistics();
        return ResponseEntity.ok(response);
    }
    @GetMapping("/users")
    public ResponseEntity<Page<AdminuserResponce>>getAllUsers(@RequestParam(defaultValue = "0")int page,
                                                              @RequestParam(defaultValue = "1")int size){
        return  ResponseEntity.ok(adminService.getAllUsers(page,size));

    }
    @PatchMapping("/users/{userId}/status")
    public  ResponseEntity<AdminuserResponce>updateUsersStatus( @PathVariable Long userId,
                                                                @Valid @RequestBody UpdateUserStatusrequest request,
                                                                @AuthenticationPrincipal Jwt jwt){
        String email=jwt.getSubject();
        AdminuserResponce responce=adminService.updateUserStatus(
                userId,request.getEnabled(),
                jwt.getSubject()
        );
        return ResponseEntity.ok(responce);
    }
    @GetMapping("/jobs")
    public ResponseEntity<Page<AdminJobResponce>> getAllJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                adminService.getllJobs(page, size)
        );
    }
    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<Void>deleteJob(@PathVariable Long jobId){
        adminService.deleteJob(jobId);
        return  ResponseEntity.noContent().build();

    }




}
