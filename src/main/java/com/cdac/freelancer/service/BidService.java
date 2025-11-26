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
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BidService {

    private final BidRepository bidRepository;
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;

    public BidService(BidRepository bidRepository,
                      ProjectRepository projectRepository,
                      NotificationService notificationService) {
        this.bidRepository = bidRepository;
        this.projectRepository = projectRepository;
        this.notificationService = notificationService;
    }

    public Bid createBid(CreateBidRequest req, User freelancer) {
        Project project = projectRepository.findById(req.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (freelancer.getId().equals(project.getClientId())) {
            throw new BadRequestException("Client cannot bid on own project");
        }

        Bid bid = new Bid();
        bid.setProjectId(project.getId());
        bid.setFreelancerId(freelancer.getId());
        bid.setAmount(req.getAmount());
        bid.setProposalText(req.getProposalText());

        Bid saved = bidRepository.save(bid);

        return saved;
    }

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

    public void deleteBid(String id, User freelancer) {
        Bid bid = getById(id);
        if (!freelancer.getId().equals(bid.getFreelancerId())) {
            throw new ResourceNotFoundException("Bid not found for this freelancer");
        }
        if (bid.getStatus() != Bid.Status.PENDING) {
            throw new BadRequestException("Only pending bids can be deleted");
        }
        bidRepository.delete(bid);
    }

    public Bid getById(String id) {
        return bidRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bid not found"));
    }

    public List<Bid> getBidsForProject(Project project) {
        return bidRepository.findByProjectId(project.getId());
    }

    public BidStatistics getStatisticsForProject(Project project) {
        List<Bid> bids = bidRepository.findByProjectId(project.getId());
        long total = bids.size();
        BigDecimal avg = BigDecimal.ZERO;
        if (total > 0) {
            BigDecimal sum = bids.stream()
                    .map(Bid::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            avg = sum.divide(BigDecimal.valueOf(total));
        }
        return new BidStatistics(total, avg);
    }
}
