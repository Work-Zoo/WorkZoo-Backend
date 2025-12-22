package com.cdac.freelancer.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    // KEEP THIS CONTROLLER EMPTY FOR NOW
    // All user-related endpoints are handled in AdminUserController
    // and all project-related endpoints are handled in AdminProjectController

    @GetMapping("/ping")
    public String ping() {
        return "Admin API OK";
    }
}
