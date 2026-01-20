package com.cdac.freelancer.controller;

import com.cdac.freelancer.model.Dispute;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.service.DisputeService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disputes")
public class DisputeController {

    private final DisputeService disputeService;

    public DisputeController(DisputeService disputeService) {
        this.disputeService = disputeService;
    }

    public static class RaiseDisputeRequest {
        @NotNull
        public String projectId;
        @NotBlank
        public String reason;
        public String description;
    }

    public static class ResolveDisputeRequest {
        @NotBlank
        public String action; // RESOLVE / REJECT / REFUND
        public String adminNote;
    }

    @PostMapping
    public Dispute raise(@AuthenticationPrincipal User user, @RequestBody RaiseDisputeRequest req) {
        return disputeService.raiseDispute(req.projectId, req.reason, req.description, user);
    }

    @GetMapping("/project/{projectId}")
    public List<Dispute> byProject(@AuthenticationPrincipal User user, @PathVariable String projectId) {
        return disputeService.getByProject(projectId, user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/all")
    public List<Dispute> adminAll() {
        return disputeService.adminAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/{disputeId}/resolve")
    public Dispute adminResolve(@PathVariable String disputeId, @RequestBody ResolveDisputeRequest req) {
        return disputeService.adminResolve(disputeId, req.action, req.adminNote);
    }
}
