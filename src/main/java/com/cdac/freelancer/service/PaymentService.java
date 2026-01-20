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

        // Mark project escrowed (minimal escrow-like flow)
        Project project = projectRepository.findById(payment.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        if (project.getPaymentStatus() == Project.PaymentStatus.UNPAID) {
            project.setPaymentStatus(Project.PaymentStatus.ESCROWED);
            project.setEscrowPaymentId(payment.getId());
            project.setEscrowAmount(payment.getAmount());
            projectRepository.save(project);
        }

        return new PaymentVerificationResponse(true, "Payment verified successfully (mock)");
    }

    public PaymentVerificationResponse releaseEscrow(String projectId, User client) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        if (!client.getId().equals(project.getClientId())) {
            throw new BadRequestException("Only project client can release escrow");
        }

        if (project.getPaymentStatus() != Project.PaymentStatus.ESCROWED) {
            throw new BadRequestException("Project is not in ESCROWED state");
        }

        Payment payment = paymentRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for project"));

        // Release payment
        payment.setStatus(Payment.Status.RELEASED);
        paymentRepository.save(payment);

        // Mark project completed
        project.setPaymentStatus(Project.PaymentStatus.RELEASED);
        project.setStatus(Project.Status.COMPLETED);
        project.setCompleted(true);
        projectRepository.save(project);

        return new PaymentVerificationResponse(true, "Payment released & project marked completed");
    }


    public PaymentVerificationResponse refundEscrowAdmin(String projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        Payment payment = paymentRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for project"));

        payment.setStatus(Payment.Status.REFUNDED);
        paymentRepository.save(payment);

        project.setPaymentStatus(Project.PaymentStatus.REFUNDED);
        projectRepository.save(project);

        return new PaymentVerificationResponse(true, "Refund processed (mock)");
    }
}
