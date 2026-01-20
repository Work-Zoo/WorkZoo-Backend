package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.project.CreateProjectRequest;
import com.cdac.freelancer.dto.project.ProjectSearchRequest;
import com.cdac.freelancer.dto.project.UpdateProjectRequest;
import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping
    public Project create(@AuthenticationPrincipal User client,
                          @Valid @RequestBody CreateProjectRequest req) {
        return projectService.createProject(req, client);
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PutMapping("/{id}")
    public Project update(@PathVariable String id,
                          @AuthenticationPrincipal User client,
                          @RequestBody UpdateProjectRequest req) {
        return projectService.updateProject(id, req, client);
    }

    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id,
                       @AuthenticationPrincipal User client) {
        projectService.deleteProject(id, client);
    }

    @GetMapping("/{id}")
    public Project get(@PathVariable String id) {
        return projectService.getById(id);
    }

    @GetMapping
    public List<Project> search(ProjectSearchRequest req) {
        return projectService.search(req);
    }

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping("/me")
    public List<Project> myProjects(@AuthenticationPrincipal User client) {
        return projectService.getProjectsForClient(client);
    }

    @PreAuthorize("hasRole('FREELANCER')")
    @GetMapping("/assigned")
    public List<Project> assigned(@AuthenticationPrincipal User freelancer) {
        return projectService.getProjectsForFreelancer(freelancer);
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PatchMapping("/{id}/complete")
    public Project completeProject(@PathVariable String id,
                                   @AuthenticationPrincipal User client) {
        Project project = projectService.getById(id);
        if (!project.getClientId().equals(client.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        project.setCompleted(true);
        project.setStatus(Project.Status.COMPLETED);
        return projectService.save(project);
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PatchMapping("/{id}/submission-settings")
    public Project setSubmissionSettings(@PathVariable String id,
                                         @AuthenticationPrincipal User client,
                                         @RequestBody com.cdac.freelancer.dto.project.SubmissionSettingsRequest req) {
        return projectService.setSubmissionSettings(id, client, req);
    }

    @PreAuthorize("hasRole('FREELANCER')")
    @PatchMapping("/{id}/submit")
    public Project submitWork(@PathVariable String id,
                              @AuthenticationPrincipal User freelancer,
                              @RequestBody com.cdac.freelancer.dto.project.SubmitWorkRequest req) {
        return projectService.submitWork(id, freelancer, req);
    }


}
