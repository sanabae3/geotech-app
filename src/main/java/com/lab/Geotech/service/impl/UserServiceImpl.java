package com.lab.Geotech.service.impl;

import com.lab.Geotech.constant.Role;
import com.lab.Geotech.constant.Status;
import com.lab.Geotech.dto.LoginRequest;
import com.lab.Geotech.dto.LoginResponse;
import com.lab.Geotech.dto.SignupRequest;
import com.lab.Geotech.entity.User;
import com.lab.Geotech.repository.UserDao;
import com.lab.Geotech.security.CustomerUserDetailsService;
import com.lab.Geotech.security.JwtUtil;
import com.lab.Geotech.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired private UserDao userDao;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private CustomerUserDetailsService userDetailsService;
    @Autowired private JwtUtil jwtUtil;

    @Override
    public ResponseEntity<String> signUp(SignupRequest request) {
        if (userDao.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setContactNumber(request.getContactNumber());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setStatus(Status.PENDING);

        userDao.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    @Override
    public ResponseEntity<LoginResponse> login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
            User user = userDao.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            String accessToken = jwtUtil.generateAccessToken(userDetails.getUsername());
            String refreshToken = jwtUtil.generateRefreshToken(userDetails.getUsername());

            user.setRefreshToken(refreshToken);
            userDao.save(user);

            return ResponseEntity.ok(new LoginResponse(accessToken, refreshToken, "Login successful"));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401)
                    .body(new LoginResponse(null, null, "Invalid email or password"));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(new LoginResponse(null, null, "Login failed"));
        }
    }

    @Override
    public ResponseEntity<LoginResponse> refreshToken(String refreshToken) {
        try {
            String email = jwtUtil.extractRefreshClaims(refreshToken).getSubject();
            User user = userDao.findByEmail(email).orElseThrow();

            if (!refreshToken.equals(user.getRefreshToken())) {
                return ResponseEntity.status(401)
                        .body(new LoginResponse(null, null, "Invalid refresh token"));
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);
            String newAccessToken = jwtUtil.generateAccessToken(email);

            return ResponseEntity.ok(new LoginResponse(newAccessToken, refreshToken, "Token refreshed"));
        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(new LoginResponse(null, null, "Refresh failed"));
        }
    }
}