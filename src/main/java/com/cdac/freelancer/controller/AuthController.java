package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.auth.AuthResponse;
import com.cdac.freelancer.dto.auth.LoginRequest;
import com.cdac.freelancer.dto.auth.RegisterRequest;
import com.cdac.freelancer.dto.auth.ResetPasswordRequest;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @GetMapping("/me")
    public User me(@AuthenticationPrincipal User user) {
        return user;
    }

    @PostMapping("/reset-password")
    public void resetPassword(@AuthenticationPrincipal User user,
                              @Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(user, req);
    }
}
