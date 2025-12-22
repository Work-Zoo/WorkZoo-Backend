package com.cdac.freelancer.repository;

import com.cdac.freelancer.dto.project.ProjectTrend;
import com.cdac.freelancer.model.Project;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface ProjectRepository extends MongoRepository<Project, String> {

    long countByApproved(boolean approved);

    long countByStatus(String status);

    List<Project> findByClientId(String clientId);

    List<Project> findBySkillsContaining(String skill);

    List<Project> findByAssignedFreelancerId(String freelancerId);

    @Aggregation(pipeline = {
            "{ $match: { created: { $gte: ?0 } } }",
            "{ $group: { _id: { $dateToString: { format: '%Y-%m-%d', date: '$created' } }, count: { $sum: 1 } } }",
            "{ $sort: { _id: 1 } }"
    })
    List<ProjectTrend> countProjectsLast7Days(LocalDate fromDate);

}
