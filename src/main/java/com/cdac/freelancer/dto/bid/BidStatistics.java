package com.cdac.freelancer.dto.bid;

import java.math.BigDecimal;

public class BidStatistics {

    private long count;
    private BigDecimal averageAmount;
    private BigDecimal minBid;
    private BigDecimal maxBid;
    private BigDecimal averageBid;

    public BidStatistics() {
    }

    public BidStatistics(long totalBids, BigDecimal averageAmount) {
        this.count = totalBids;
        this.averageAmount = averageAmount;
    }

    public BidStatistics(long count,
                         BigDecimal minBid,
                         BigDecimal maxBid,
                         BigDecimal averageBid) {
        this.count = count;
        this.minBid = minBid;
        this.maxBid = maxBid;
        this.averageBid = averageBid;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public BigDecimal getAverageAmount() {
        return averageAmount;
    }

    public void setAverageAmount(BigDecimal averageAmount) {
        this.averageAmount = averageAmount;
    }

    public BigDecimal getMinBid() {
        return minBid;
    }

    public void setMinBid(BigDecimal minBid) {
        this.minBid = minBid;
    }

    public BigDecimal getMaxBid() {
        return maxBid;
    }

    public void setMaxBid(BigDecimal maxBid) {
        this.maxBid = maxBid;
    }


    public BigDecimal getAverageBid() {
        return averageBid;
    }

    public void setAverageBid(BigDecimal averageBid) {
        this.averageBid = averageBid;
    }
}
