package com.cdac.freelancer.model;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Document(collection = "projects")
@CompoundIndexes({
        @CompoundIndex(name = "idx_project_client", def = "{'clientId': 1}"),
        @CompoundIndex(name = "idx_project_assigned_freelancer", def = "{'assignedFreelancerId': 1}"),
        @CompoundIndex(name = "idx_project_budget", def = "{'budgetMin': 1, 'budgetMax': 1}")
})
public class Project {

    public String getSubmissionFileUrl() {
        return submissionFileUrl;
    }

    public void setSubmissionFileUrl(String submissionFileUrl) {
        this.submissionFileUrl = submissionFileUrl;
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public void setSubmitted(boolean submitted) {
        this.submitted = submitted;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getAcceptedBidId() {
        return acceptedBidId;
    }

    public void setAcceptedBidId(String acceptedBidId) {
        this.acceptedBidId = acceptedBidId;
    }

    public enum Status {
        OPEN,
        IN_PROGRESS,
        SUBMITTED,
        COMPLETED,
        CANCELLED
    }

    public enum PaymentStatus {
        UNPAID,
        ESCROWED,
        RELEASED,
        REFUNDED
    }

    @Id
    private String id;

    private String title;

    private String description;

    private String clientId;

    private List<String> skills;

    private String assignedFreelancerId;

    private Status status = Status.OPEN;

    private BigDecimal budgetMin;
    private BigDecimal budgetMax;

    private Instant deadline;

    private boolean approved = false;

    private String submissionFileUrl;
    private boolean submitted;
    private boolean completed;

    @CreatedDate
    private LocalDate created;

    private String acceptedBidId;

    // Minimal escrow/payment tracking (compatible with current mock payment flow)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;
    private String escrowPaymentId;
    private BigDecimal escrowAmount;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    // client instructions
    private String submissionDriveLink;
    private String submissionEmail;

    // freelancer delivery metadata
    private String deliveryNote;
    private Instant deliveredAt;

    public String getSubmissionDriveLink() { return submissionDriveLink; }
    public void setSubmissionDriveLink(String submissionDriveLink) { this.submissionDriveLink = submissionDriveLink; this.updatedAt = Instant.now(); }

    public String getSubmissionEmail() { return submissionEmail; }
    public void setSubmissionEmail(String submissionEmail) { this.submissionEmail = submissionEmail; this.updatedAt = Instant.now(); }

    public String getDeliveryNote() { return deliveryNote; }
    public void setDeliveryNote(String deliveryNote) { this.deliveryNote = deliveryNote; this.updatedAt = Instant.now(); }

    public Instant getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; this.updatedAt = Instant.now(); }

    public Project() {
    }

    public String getId() {
        return id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
        this.updatedAt = Instant.now();
    }

    public String getAssignedFreelancerId() {
        return assignedFreelancerId;
    }

    public void setAssignedFreelancerId(String assignedFreelancerId) {
        this.assignedFreelancerId = assignedFreelancerId;
        this.updatedAt = Instant.now();
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public BigDecimal getBudgetMin() {
        return budgetMin;
    }

    public void setBudgetMin(BigDecimal budgetMin) {
        this.budgetMin = budgetMin;
        this.updatedAt = Instant.now();
    }

    public BigDecimal getBudgetMax() {
        return budgetMax;
    }

    public void setBudgetMax(BigDecimal budgetMax) {
        this.budgetMax = budgetMax;
        this.updatedAt = Instant.now();
    }

    public Instant getDeadline() {
        return deadline;
    }

    public void setDeadline(Instant deadline) {
        this.deadline = deadline;
        this.updatedAt = Instant.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = Instant.now();
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public List<String> getSkills() {return skills;}

    public void setSkills(List<String> skills) {this.skills = skills;}

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = Instant.now();
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
        this.updatedAt = Instant.now();
    }

    public String getEscrowPaymentId() {
        return escrowPaymentId;
    }

    public void setEscrowPaymentId(String escrowPaymentId) {
        this.escrowPaymentId = escrowPaymentId;
        this.updatedAt = Instant.now();
    }

    public java.math.BigDecimal getEscrowAmount() {
        return escrowAmount;
    }

    public void setEscrowAmount(java.math.BigDecimal escrowAmount) {
        this.escrowAmount = escrowAmount;
        this.updatedAt = Instant.now();
    }
}
