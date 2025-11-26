package com.cdac.freelancer.dto.bid;

import java.math.BigDecimal;

public class BidStatistics {

    private long totalBids;
    private BigDecimal averageAmount;

    public BidStatistics() {
    }

    public BidStatistics(long totalBids, BigDecimal averageAmount) {
        this.totalBids = totalBids;
        this.averageAmount = averageAmount;
    }

    public long getTotalBids() {
        return totalBids;
    }

    public void setTotalBids(long totalBids) {
        this.totalBids = totalBids;
    }

    public BigDecimal getAverageAmount() {
        return averageAmount;
    }

    public void setAverageAmount(BigDecimal averageAmount) {
        this.averageAmount = averageAmount;
    }
}
