package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Project;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProjectRepository extends MongoRepository<Project, String> {

    List<Project> findByClientId(String clientId);

    List<Project> findBySkillsContaining(String skill);

    List<Project> findByAssignedFreelancerId(String freelancerId);
}
