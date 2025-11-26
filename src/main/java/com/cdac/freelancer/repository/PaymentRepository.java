package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Payment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PaymentRepository extends MongoRepository<Payment, String> {

    Optional<Payment> findByProviderOrderId(String providerOrderId);

    Optional<Payment> findByProjectId(String projectId);
}
