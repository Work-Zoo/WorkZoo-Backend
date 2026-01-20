package com.cdac.freelancer.service;

import com.cdac.freelancer.exception.BadRequestException;
import com.cdac.freelancer.exception.ResourceNotFoundException;
import com.cdac.freelancer.model.Dispute;
import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.DisputeRepository;
import com.cdac.freelancer.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisputeService {

    private final DisputeRepository disputeRepository;
    private final ProjectRepository projectRepository;
    private final PaymentService paymentService;

    public DisputeService(DisputeRepository disputeRepository,
                          ProjectRepository projectRepository,
                          PaymentService paymentService) {
        this.disputeRepository = disputeRepository;
        this.projectRepository = projectRepository;
        this.paymentService = paymentService;
    }

    public Dispute raiseDispute(String projectId, String reason, String description, User user) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        boolean isClient = user.getId().equals(project.getClientId());
        boolean isAssignedFreelancer = project.getAssignedFreelancerId() != null
                && user.getId().equals(project.getAssignedFreelancerId());

        if (!isClient && !isAssignedFreelancer && user.getRole() != User.Role.ADMIN) {
            throw new BadRequestException("Only project client/freelancer can raise a dispute");
        }

        Dispute dispute = new Dispute();
        dispute.setProjectId(projectId);
        dispute.setRaisedByUserId(user.getId());
        dispute.setReason(reason);
        dispute.setDescription(description);
        dispute.setStatus(Dispute.Status.OPEN);

        return disputeRepository.save(dispute);
    }

    public List<Dispute> getByProject(String projectId, User user) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        boolean isClient = user.getId().equals(project.getClientId());
        boolean isAssignedFreelancer = project.getAssignedFreelancerId() != null
                && user.getId().equals(project.getAssignedFreelancerId());

        if (!isClient && !isAssignedFreelancer && user.getRole() != User.Role.ADMIN) {
            throw new BadRequestException("Not allowed to view disputes for this project");
        }

        return disputeRepository.findByProjectId(projectId);
    }

    public List<Dispute> adminAll() {
        return disputeRepository.findAll();
    }

    public Dispute adminResolve(String disputeId, String action, String adminNote) {
        Dispute dispute = disputeRepository.findById(disputeId)
                .orElseThrow(() -> new ResourceNotFoundException("Dispute not found"));

        dispute.setAdminNote(adminNote);
        dispute.setResolutionAction(action);

        if ("REFUND".equalsIgnoreCase(action)) {
            paymentService.refundEscrowAdmin(dispute.getProjectId());
            dispute.setStatus(Dispute.Status.RESOLVED);
        } else if ("REJECT".equalsIgnoreCase(action)) {
            dispute.setStatus(Dispute.Status.REJECTED);
        } else {
            dispute.setStatus(Dispute.Status.RESOLVED);
        }

        return disputeRepository.save(dispute);
    }
}
