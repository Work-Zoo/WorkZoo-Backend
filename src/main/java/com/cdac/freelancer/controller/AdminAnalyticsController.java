package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.project.ProjectTrend;
import com.cdac.freelancer.repository.UserRepository;
import com.cdac.freelancer.repository.ProjectRepository;
import com.cdac.freelancer.repository.BidRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminAnalyticsController {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final BidRepository bidRepository;

    public AdminAnalyticsController(
            UserRepository userRepository,
            ProjectRepository projectRepository,
            BidRepository bidRepository
    ) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.bidRepository = bidRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Map<String, Object> getStats() {

        long userCount = userRepository.count();
        long clientCount = userRepository.countByRole("CLIENT");
        long freelancerCount = userRepository.countByRole("FREELANCER");
        long adminCount = userRepository.countByRole("ADMIN");
        long activeUsers = userRepository.countByActive(true);
        long suspendedUsers = userRepository.countByActive(false);

        long totalProjects = projectRepository.count();
        long approvedProjects = projectRepository.countByApproved(true);
        long pendingProjects = projectRepository.countByApproved(false);
        long completedProjects = projectRepository.countByStatus("COMPLETED");
        long activeProjects = projectRepository.countByStatus("ACTIVE");

        long totalBids = bidRepository.count();

        // Last 7 days project chart
        LocalDate today = LocalDate.now();
        List<ProjectTrend> projectTrend = projectRepository.countProjectsLast7Days(today.minusDays(6));
        return Map.of(
                "users", Map.of(
                        "total", userCount,
                        "clients", clientCount,
                        "freelancers", freelancerCount,
                        "admins", adminCount,
                        "active", activeUsers,
                        "suspended", suspendedUsers
                ),
                "projects", Map.of(
                        "total", totalProjects,
                        "approved", approvedProjects,
                        "pending", pendingProjects,
                        "completed", completedProjects,
                        "active", activeProjects
                ),
                "bids", Map.of(
                        "total", totalBids
                ),
                "charts", Map.of(
                        "projectsLast7Days", projectTrend
                )
        );
    }
}
