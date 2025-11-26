package com.cdac.freelancer.controller;

import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.ProjectRepository;
import com.cdac.freelancer.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public AdminController(UserRepository userRepository,
                           ProjectRepository projectRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    @GetMapping("/users")
    public List<User> users() {
        return userRepository.findAll();
    }

    @GetMapping("/projects")
    public List<Project> projects() {
        return projectRepository.findAll();
    }
}
