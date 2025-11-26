package com.cdac.freelancer.dto.bid;

import java.math.BigDecimal;

public class UpdateBidRequest {

    private BigDecimal amount;
    private String proposalText;

    public UpdateBidRequest() {
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getProposalText() {
        return proposalText;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setProposalText(String proposalText) {
        this.proposalText = proposalText;
    }
}
