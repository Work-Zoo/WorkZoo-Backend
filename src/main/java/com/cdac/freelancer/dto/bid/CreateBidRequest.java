package com.cdac.freelancer.dto.bid;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreateBidRequest {

    @NotBlank
    private String projectId;

    @NotNull
    private BigDecimal amount;

    private String proposalText;

    public CreateBidRequest() {
    }

    public String getProjectId() {
        return projectId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getProposalText() {
        return proposalText;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setProposalText(String proposalText) {
        this.proposalText = proposalText;
    }
}
