package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.bid.BidStatistics;
import com.cdac.freelancer.dto.bid.CreateBidRequest;
import com.cdac.freelancer.dto.bid.UpdateBidRequest;
import com.cdac.freelancer.model.Bid;
import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.service.BidService;
import com.cdac.freelancer.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bids")
public class BidController {

    private final BidService bidService;
    private final ProjectService projectService;

    public BidController(BidService bidService, ProjectService projectService) {
        this.bidService = bidService;
        this.projectService = projectService;
    }

    @PreAuthorize("hasRole('FREELANCER')")
    @PostMapping
    public Bid create(@AuthenticationPrincipal User freelancer,
                      @Valid @RequestBody CreateBidRequest req) {
        return bidService.createBid(req, freelancer);
    }

    @PreAuthorize("hasRole('FREELANCER')")
    @PutMapping("/{id}")
    public Bid update(@PathVariable String id,
                      @AuthenticationPrincipal User freelancer,
                      @RequestBody UpdateBidRequest req) {
        return bidService.updateBid(id, req, freelancer);
    }

    @PreAuthorize("hasRole('FREELANCER')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id,
                       @AuthenticationPrincipal User freelancer) {
        bidService.deleteBid(id, freelancer);
    }

    @PreAuthorize("hasRole('FREELANCER')")
    @GetMapping("/me")
    public List<Bid> myBids(@AuthenticationPrincipal User freelancer) {
        return bidService.getBidsForFreelancer(freelancer);
    }


    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/{id}/accept")
    public Project acceptBid(@PathVariable String id,
                             @AuthenticationPrincipal User client) {
        return bidService.acceptBid(id, client);
    }


    @GetMapping("/{id}")
    public Bid get(@PathVariable String id) {
        return bidService.getById(id);
    }

    @GetMapping("/project/{projectId}")
    public List<Bid> getForProject(@PathVariable String projectId) {
        Project project = projectService.getById(projectId);
        return bidService.getBidsForProject(project);
    }

    @GetMapping("/project/{projectId}/stats")
    public BidStatistics getStats(@PathVariable String projectId) {
        Project project = projectService.getById(projectId);
        return bidService.getStatisticsForProject(project);
    }
}
