package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Dispute;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisputeRepository extends MongoRepository<Dispute, String> {

    List<Dispute> findByProjectId(String projectId);
}
