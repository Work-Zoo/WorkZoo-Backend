package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Bid;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BidRepository extends MongoRepository<Bid, String> {

    List<Bid> findByProjectId(String projectId);

    List<Bid> findByFreelancerId(String freelancerId);

    long countByProjectId(String projectId);
}
