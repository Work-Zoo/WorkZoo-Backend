package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {

    Optional<User> findByEmail(String email);

    long countByRole(String role);

    long countByActive(boolean active);

    boolean existsByEmail(String email);
}
