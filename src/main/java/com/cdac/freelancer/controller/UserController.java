package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.user.AvatarUploadRequest;
import com.cdac.freelancer.exception.ResourceNotFoundException;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public User me(@AuthenticationPrincipal User user) {
        return user;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<User> all() {
        return userRepository.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public User getById(@PathVariable String id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    @PutMapping("/avatar")
    public User uploadAvatar(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AvatarUploadRequest req
    ) {
        user.setAvatar(req.getBase64Image());
        userRepository.save(user);
        return user;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/suspend")
    public User suspend(@PathVariable String id, @AuthenticationPrincipal User admin) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Prevent admin from suspending themselves or other admins
        if (u.getRole().equals("ADMIN")) {
            throw new RuntimeException("Admin accounts cannot be suspended.");
        }

        u.setActive(false);
        return userRepository.save(u);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/activate")
    public User activate(@PathVariable String id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        u.setActive(true);
        return userRepository.save(u);
    }

}
