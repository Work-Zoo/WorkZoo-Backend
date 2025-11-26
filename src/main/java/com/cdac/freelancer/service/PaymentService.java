package com.cdac.freelancer.service;

import com.cdac.freelancer.dto.payment.CreatePaymentRequest;
import com.cdac.freelancer.dto.payment.PaymentOrderResponse;
import com.cdac.freelancer.dto.payment.PaymentVerificationResponse;
import com.cdac.freelancer.dto.payment.VerifyPaymentRequest;
import com.cdac.freelancer.exception.BadRequestException;
import com.cdac.freelancer.exception.ResourceNotFoundException;
import com.cdac.freelancer.model.Payment;
import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.PaymentRepository;
import com.cdac.freelancer.repository.ProjectRepository;
import com.cdac.freelancer.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          ProjectRepository projectRepository,
                          UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    public PaymentOrderResponse createPaymentOrder(CreatePaymentRequest req, User client) {
        Project project = projectRepository.findById(req.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        if (!client.getId().equals(project.getClientId())) {
            throw new BadRequestException("Only project client can create payment");
        }

        userRepository.findById(req.getFreelancerId())
                .orElseThrow(() -> new ResourceNotFoundException("Freelancer not found"));

        String orderId = "LOCAL-" + UUID.randomUUID();

        Payment payment = new Payment();
        payment.setProjectId(project.getId());
        payment.setPayerId(client.getId());
        payment.setPayeeId(req.getFreelancerId());
        payment.setAmount(req.getAmount());
        payment.setProviderOrderId(orderId);
        payment.setStatus(Payment.Status.CREATED);

        paymentRepository.save(payment);

        return new PaymentOrderResponse(orderId, req.getAmount());
    }

    public PaymentVerificationResponse verifyPayment(VerifyPaymentRequest req, User client) {
        Payment payment = paymentRepository.findByProviderOrderId(req.getProviderOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order id"));

        if (!client.getId().equals(payment.getPayerId())) {
            throw new BadRequestException("Payment does not belong to this client");
        }

        payment.setProviderPaymentId(req.getProviderPaymentId());
        payment.setStatus(Payment.Status.SUCCESS);
        paymentRepository.save(payment);

        return new PaymentVerificationResponse(true, "Payment verified successfully (mock)");
    }
}
