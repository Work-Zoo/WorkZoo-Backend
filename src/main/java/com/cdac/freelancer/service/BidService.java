package com.cdac.freelancer.service;

import com.cdac.freelancer.dto.bid.BidStatistics;
import com.cdac.freelancer.dto.bid.CreateBidRequest;
import com.cdac.freelancer.dto.bid.UpdateBidRequest;
import com.cdac.freelancer.exception.BadRequestException;
import com.cdac.freelancer.exception.ResourceNotFoundException;
import com.cdac.freelancer.model.Bid;
import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.BidRepository;
import com.cdac.freelancer.repository.ProjectRepository;
import com.cdac.freelancer.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import com.cdac.freelancer.model.Notification;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Service
public class BidService {

    private final BidRepository bidRepository;
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public BidService(BidRepository bidRepository,
                      ProjectRepository projectRepository,
                      UserRepository userRepository,
                      NotificationService notificationService) {
        this.bidRepository = bidRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    /* ================= CREATE BID ================= */

    public Bid createBid(CreateBidRequest req, User freelancer) {
        Project project = projectRepository.findById(req.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (freelancer.getId().equals(project.getClientId())) {
            throw new BadRequestException("Client cannot bid on own project");
        }

        if (project.getStatus() != Project.Status.OPEN) {
            throw new BadRequestException("Bidding is closed for this project");
        }

        Bid bid = new Bid();
        bid.setProjectId(project.getId());
        bid.setFreelancerId(freelancer.getId());
        bid.setAmount(req.getAmount());
        bid.setProposalText(req.getProposalText());
        bid.setStatus(Bid.Status.PENDING);

        return bidRepository.save(bid);
    }

    /* ================= ACCEPT BID (CLIENT) ================= */

    public Project acceptBid(String bidId, User client) {
        Bid bid = bidRepository.findById(bidId)
                .orElseThrow(() -> new ResourceNotFoundException("Bid not found"));

        Project project = projectRepository.findById(bid.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (!project.getClientId().equals(client.getId())) {
            throw new AccessDeniedException("Not project owner");
        }

        if (project.getStatus() != Project.Status.OPEN) {
            throw new BadRequestException("Project already assigned");
        }

        // assign freelancer
        project.setAcceptedBidId(bid.getId());
        project.setAssignedFreelancerId(bid.getFreelancerId());
        project.setStatus(Project.Status.IN_PROGRESS);

        // update bid statuses
        List<Bid> bids = bidRepository.findByProjectId(project.getId());
        for (Bid b : bids) {
            if (b.getId().equals(bidId)) {
                b.setStatus(Bid.Status.ACCEPTED);
            } else {
                b.setStatus(Bid.Status.REJECTED);
            }
            bidRepository.save(b);
        }

        // fetch freelancer user
        User freelancer = userRepository.findById(bid.getFreelancerId())
                .orElseThrow(() -> new ResourceNotFoundException("Freelancer not found"));

        // send notification
        notificationService.notify(
                freelancer,
                Notification.Type.BID,
                "Bid Accepted 🎉",
                "Your bid has been accepted for the project: " + project.getTitle()
        );


        return projectRepository.save(project);
    }

    /* ================= UPDATE BID ================= */

    public Bid updateBid(String id, UpdateBidRequest req, User freelancer) {
        Bid bid = getById(id);

        if (!freelancer.getId().equals(bid.getFreelancerId())) {
            throw new ResourceNotFoundException("Bid not found for this freelancer");
        }

        if (bid.getStatus() != Bid.Status.PENDING) {
            throw new BadRequestException("Only pending bids can be updated");
        }

        if (req.getAmount() != null) {
            bid.setAmount(req.getAmount());
        }
        if (req.getProposalText() != null) {
            bid.setProposalText(req.getProposalText());
        }

        return bidRepository.save(bid);
    }

    /* ================= DELETE BID ================= */

    public void deleteBid(String id, User user) {
        Bid bid = getById(id);

        boolean isFreelancer = bid.getFreelancerId().equals(user.getId());
        boolean isClient = projectRepository
                .findById(bid.getProjectId())
                .map(p -> p.getClientId().equals(user.getId()))
                .orElse(false);

        if (!isFreelancer && !isClient) {
            throw new AccessDeniedException("Not allowed to delete this bid");
        }

        if (bid.getStatus() != Bid.Status.PENDING) {
            throw new BadRequestException("Only pending bids can be deleted");
        }

        bidRepository.delete(bid);
    }

    /* ================= FETCH ================= */

    public Bid getById(String id) {
        return bidRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bid not found"));
    }


    public List<Bid> getBidsForFreelancer(User freelancer) {
        return bidRepository.findByFreelancerId(freelancer.getId());
    }

    public List<Bid> getBidsForProject(Project project) {
        return bidRepository.findByProjectId(project.getId());
    }

    /* ================= STATISTICS (FIXED) ================= */

    public BidStatistics getStatisticsForProject(Project project) {
        List<Bid> bids = bidRepository.findByProjectId(project.getId());

        if (bids.isEmpty()) {
            return new BidStatistics(
                    0,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }

        BigDecimal min = bids.stream()
                .map(Bid::getAmount)
                .min(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        BigDecimal max = bids.stream()
                .map(Bid::getAmount)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);

        BigDecimal sum = bids.stream()
                .map(Bid::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avg = sum.divide(
                BigDecimal.valueOf(bids.size()),
                2,
                RoundingMode.HALF_UP
        );

        return new BidStatistics(
                bids.size(),
                min,
                max,
                avg
        );
    }
}
