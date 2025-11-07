// src/main/java/com/lab/Geotech/controller/UserController.java
package com.lab.Geotech.controller;

import com.lab.Geotech.dto.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.lab.Geotech.dto.UserProfile;

@RequestMapping("/user")
public interface UserController {

    @PostMapping("/signup")
    ResponseEntity<String> signUp(@Valid @RequestBody SignupRequest request);

    @PostMapping("/login")
    ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                        HttpServletResponse response);


    // ADD @AuthenticationPrincipal HERE
    @GetMapping("/profile")
    ResponseEntity<UserProfile> getProfile(@AuthenticationPrincipal UserDetails userDetails);


    @PostMapping("/refresh")
    ResponseEntity<LoginResponse> refresh(HttpServletRequest request, HttpServletResponse response);

    @PostMapping("/logout")
    ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response);
}