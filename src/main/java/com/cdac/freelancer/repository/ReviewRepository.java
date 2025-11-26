package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Review;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ReviewRepository extends MongoRepository<Review, String> {

    List<Review> findByRevieweeId(String revieweeId);
}
