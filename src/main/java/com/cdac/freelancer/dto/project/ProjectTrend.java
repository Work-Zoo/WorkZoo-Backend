package com.cdac.freelancer.dto.project;

import lombok.Data;

@Data
public class ProjectTrend {
    private String _id;   // Mongo group key (the date string)
    private long count;
}
