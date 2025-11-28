package com.cdac.freelancer.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class CreateProjectRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String description;

    private BigDecimal budgetMin;
    private BigDecimal budgetMax;

    @NotNull
    private List<String> skills;

    @NotNull
    private Instant deadline;

    public CreateProjectRequest() {
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getBudgetMin() {
        return budgetMin;
    }

    public BigDecimal getBudgetMax() {
        return budgetMax;
    }

    public Instant getDeadline() {
        return deadline;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setBudgetMin(BigDecimal budgetMin) {
        this.budgetMin = budgetMin;
    }

    public void setBudgetMax(BigDecimal budgetMax) {
        this.budgetMax = budgetMax;
    }

    public void setDeadline(Instant deadline) {
        this.deadline = deadline;
    }

    public List<String> getSkills() {return skills;}

    public void setSkills(List<String> skills) {this.skills = skills;}

}
