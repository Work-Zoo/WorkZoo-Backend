package com.cdac.freelancer.dto.project;

import java.math.BigDecimal;

public class ProjectSearchRequest {

    private String keyword;
    private BigDecimal minBudget;
    private BigDecimal maxBudget;

    public ProjectSearchRequest() {
    }

    public String getKeyword() {
        return keyword;
    }

    public BigDecimal getMinBudget() {
        return minBudget;
    }

    public BigDecimal getMaxBudget() {
        return maxBudget;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public void setMinBudget(BigDecimal minBudget) {
        this.minBudget = minBudget;
    }

    public void setMaxBudget(BigDecimal maxBudget) {
        this.maxBudget = maxBudget;
    }
}
