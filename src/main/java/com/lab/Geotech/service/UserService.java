// src/main/java/com/lab/Geotech/service/UserService.java
package com.lab.Geotech.service;

import com.lab.Geotech.dto.LoginRequest;
import com.lab.Geotech.dto.LoginResponse;
import com.lab.Geotech.dto.SignupRequest;
import org.springframework.http.ResponseEntity;

public interface UserService {
    ResponseEntity<String> signUp(SignupRequest request);
    ResponseEntity<LoginResponse> login(LoginRequest request);
    ResponseEntity<LoginResponse> refreshToken(String refreshToken);
}