package com.lab.Geotech.controller.impl;

import com.lab.Geotech.controller.UserController;
import com.lab.Geotech.dto.*;
import com.lab.Geotech.entity.User;
import com.lab.Geotech.repository.UserDao;
import com.lab.Geotech.security.CustomerUserDetailsService;
import com.lab.Geotech.security.JwtUtil;
import com.lab.Geotech.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserControllerImpl implements UserController {

    private final UserService userService;
    private final UserDao userDao;                    // ← direct DAO for profile lookup
    private final JwtUtil jwtUtil;                    // ← kept for future use if needed
    private final CustomerUserDetailsService userDetailsService; // ← kept for consistency

    /* ------------------------------------------------- SIGNUP ------------------------------------------------- */
    @Override
    public ResponseEntity<String> signUp(@Valid SignupRequest request) {
        return userService.signUp(request);
    }

    /* ------------------------------------------------- LOGIN -------------------------------------------------- */
    @Override
    public ResponseEntity<LoginResponse> login(@Valid LoginRequest request,
                                               HttpServletResponse response) {
        ResponseEntity<LoginResponse> resp = userService.login(request);
        LoginResponse body = resp.getBody();

        // Set refresh token as HttpOnly cookie; do NOT return it in the body
        if (body != null && body.getRefreshToken() != null) {
            Cookie cookie = new Cookie("refresh_token", body.getRefreshToken());
            cookie.setHttpOnly(true);
            cookie.setSecure(false);                  // set true in prod (HTTPS)
            cookie.setPath("/");
            cookie.setMaxAge(7 * 24 * 60 * 60);      // 7 days
            response.addCookie(cookie);

            body.setRefreshToken(null);              // don’t expose refresh token in JSON
        }
        return resp;
    }

    /* ------------------------------------------------- PROFILE ------------------------------------------------ */
    @Override
    public ResponseEntity<UserProfile> getProfile(@AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername(); // from JWT

        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));

        UserProfile profile = UserProfile.builder()
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .contactNumber(user.getContactNumber())
                .role(user.getRole())
                .build();

        return ResponseEntity.ok(profile);
    }

    /* ------------------------------------------------- REFRESH ------------------------------------------------ */
    @Override
    public ResponseEntity<LoginResponse> refresh(HttpServletRequest request,
                                                 HttpServletResponse response) {
        String token = null;
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("refresh_token".equals(c.getName())) {
                    token = c.getValue();
                    break;
                }
            }
        }

        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401)
                    .body(new LoginResponse(null, null, "NO_REFRESH_TOKEN"));
        }

        // Delegate to service (Option A: reuse same refresh, mint new access)
        return userService.refreshToken(token);
    }

    /* ------------------------------------------------- LOGOUT ------------------------------------------------- */
    @Override
    public ResponseEntity<String> logout(HttpServletRequest request,
                                         HttpServletResponse response) {
        Cookie cookie = new Cookie("refresh_token", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);          // delete cookie
        cookie.setHttpOnly(true);
        cookie.setSecure(false);      // set true in prod (HTTPS)
        response.addCookie(cookie);
        return ResponseEntity.ok("Logged out");
    }
}
