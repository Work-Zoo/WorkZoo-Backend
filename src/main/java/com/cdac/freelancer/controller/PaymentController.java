package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.payment.CreatePaymentRequest;
import com.cdac.freelancer.dto.payment.PaymentOrderResponse;
import com.cdac.freelancer.dto.payment.PaymentVerificationResponse;
import com.cdac.freelancer.dto.payment.VerifyPaymentRequest;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/order")
    public PaymentOrderResponse createOrder(@AuthenticationPrincipal User client,
                                            @Valid @RequestBody CreatePaymentRequest req) {
        return paymentService.createPaymentOrder(req, client);
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/verify")
    public PaymentVerificationResponse verify(@AuthenticationPrincipal User client,
                                              @Valid @RequestBody VerifyPaymentRequest req) {
        return paymentService.verifyPayment(req, client);
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/release")
    public PaymentVerificationResponse release(@AuthenticationPrincipal User client,
                                               @RequestParam String projectId) {
        return paymentService.releaseEscrow(projectId, client);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/refund")
    public PaymentVerificationResponse refundAdmin(@RequestParam String projectId) {
        return paymentService.refundEscrowAdmin(projectId);
    }
}
