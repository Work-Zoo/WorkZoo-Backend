package com.cdac.freelancer.service;

import com.cdac.freelancer.dto.auth.AuthResponse;
import com.cdac.freelancer.dto.auth.LoginRequest;
import com.cdac.freelancer.dto.auth.RegisterRequest;
import com.cdac.freelancer.dto.auth.ResetPasswordRequest;
import com.cdac.freelancer.exception.BadRequestException;
import com.cdac.freelancer.exception.ResourceNotFoundException;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.UserRepository;
import com.cdac.freelancer.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.emailService = emailService;
    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        User user = new User();
        user.setFullName(req.getFullName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(req.toRoleEnum());
        user.setEnabled(true);

        userRepository.save(user);

        String token = jwtService.generateToken(user);

        // send welcome mail (best-effort)
        emailService.sendSimpleMail(
                user.getEmail(),
                "Welcome to Freelancer Portal",
                "Hi " + user.getFullName() + ",\n\nYour account has been created as " + user.getRole().name() + "."
        );

        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest req) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
            );
        } catch (BadCredentialsException ex) {
            throw new BadRequestException("Invalid credentials");
        }

        User user = userRepository
                .findByEmail(req.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        // NEW: Prevent suspended accounts from logging in
        if (!user.isActive()) {
            throw new RuntimeException("Your account is suspended. Please contact support.");
        }
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole().name());
    }

    public void resetPassword(User user, ResetPasswordRequest req) {
        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);

        emailService.sendSimpleMail(
                user.getEmail(),
                "Password changed",
                "Hi " + user.getFullName() + ",\n\nYour password has been changed successfully."
        );
    }
}
