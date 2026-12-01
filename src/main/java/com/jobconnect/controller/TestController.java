package com.jobconnect.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class TestController {
    @GetMapping("/getuser")
   public ResponseEntity<String> getuser(@AuthenticationPrincipal Jwt jwt ){
        String email=jwt.getSubject();
        return ResponseEntity.ok("done"+email);
    }
}
