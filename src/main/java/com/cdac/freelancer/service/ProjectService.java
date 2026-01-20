package com.cdac.freelancer.service;

import com.cdac.freelancer.dto.project.CreateProjectRequest;
import com.cdac.freelancer.dto.project.ProjectSearchRequest;
import com.cdac.freelancer.dto.project.UpdateProjectRequest;
import com.cdac.freelancer.exception.ResourceNotFoundException;
import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.Instant;
import com.cdac.freelancer.dto.project.SubmissionSettingsRequest;
import com.cdac.freelancer.dto.project.SubmitWorkRequest;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;

    public ProjectService(ProjectRepository projectRepository,
                          NotificationService notificationService) {
        this.projectRepository = projectRepository;
        this.notificationService = notificationService;
    }

    public Project createProject(CreateProjectRequest req, User client) {
        Project project = new Project();
        project.setTitle(req.getTitle());
        project.setDescription(req.getDescription());
        project.setBudgetMin(req.getBudgetMin());
        project.setBudgetMax(req.getBudgetMax());
        project.setDeadline(req.getDeadline());
        project.setSkills(req.getSkills());
        project.setClientId(client.getId());
        return projectRepository.save(project);
    }

    public Project updateProject(String id, UpdateProjectRequest req, User client) {
        Project project = getById(id);

        if (!client.getId().equals(project.getClientId())) {
            throw new ResourceNotFoundException("Project not found for this client");
        }

        if (StringUtils.hasText(req.getTitle())) {
            project.setTitle(req.getTitle());
        }
        if (StringUtils.hasText(req.getDescription())) {
            project.setDescription(req.getDescription());
        }
        if (req.getBudgetMin() != null) {
            project.setBudgetMin(req.getBudgetMin());
        }
        if (req.getBudgetMax() != null) {
            project.setBudgetMax(req.getBudgetMax());
        }
        if (req.getDeadline() != null) {
            project.setDeadline(req.getDeadline());
        }
        if (StringUtils.hasText(req.getStatus())) {
            project.setStatus(Project.Status.valueOf(req.getStatus().toUpperCase()));
        }

        return projectRepository.save(project);
    }

    public void deleteProject(String id, User client) {
        Project project = getById(id);
        if (!client.getId().equals(project.getClientId())) {
            throw new ResourceNotFoundException("Project not found for this client");
        }
        projectRepository.delete(project);
    }

    public Project getById(String id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    public List<Project> search(ProjectSearchRequest req) {
        List<Project> all = projectRepository.findAll();

        return all.stream()
                .filter(p -> {
                    if (StringUtils.hasText(req.getKeyword())) {
                        String k = req.getKeyword().toLowerCase();
                        return (p.getTitle() != null && p.getTitle().toLowerCase().contains(k)) ||
                               (p.getDescription() != null && p.getDescription().toLowerCase().contains(k));
                    }
                    return true;
                })
                .filter(p -> {
                    if (req.getMinBudget() != null && p.getBudgetMin() != null) {
                        return p.getBudgetMin().compareTo(req.getMinBudget()) >= 0;
                    }
                    return true;
                })
                .filter(p -> {
                    if (req.getMaxBudget() != null && p.getBudgetMax() != null) {
                        return p.getBudgetMax().compareTo(req.getMaxBudget()) <= 0;
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }
    public Project save(Project project) {
        return projectRepository.save(project);
    }


    public List<Project> getProjectsForClient(User client) {
        return projectRepository.findByClientId(client.getId());
    }

    public List<Project> findBySkillsContaining(User client) {
        return projectRepository.findBySkillsContaining(client.getId());
    }

    public List<Project> getProjectsForFreelancer(User freelancer) {
        return projectRepository.findByAssignedFreelancerId(freelancer.getId());
    }

    public Project setSubmissionSettings(String projectId, User client, SubmissionSettingsRequest req) {
        Project project = getById(projectId);
        if (!client.getId().equals(project.getClientId())) {
            throw new ResourceNotFoundException("Project not found for this client");
        }

        project.setSubmissionDriveLink(req.getSubmissionDriveLink());
        project.setSubmissionEmail(req.getSubmissionEmail());

        return projectRepository.save(project);
    }

    public Project submitWork(String projectId, User freelancer, SubmitWorkRequest req) {
        Project project = getById(projectId);

        if (project.getAssignedFreelancerId() == null ||
                !freelancer.getId().equals(project.getAssignedFreelancerId())) {
            throw new ResourceNotFoundException("Project not assigned to this freelancer");
        }

        if (req.getDeliveryLink() == null || req.getDeliveryLink().trim().isEmpty()) {
            throw new RuntimeException("Delivery link is required");
        }

        project.setSubmissionFileUrl(req.getDeliveryLink().trim());
        project.setDeliveryNote(req.getDeliveryNote());
        project.setDeliveredAt(Instant.now());
        project.setSubmitted(true);
        project.setStatus(Project.Status.SUBMITTED);

        return projectRepository.save(project);

        
    }

}
