package com.iit.trainingcenter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseDTO {
    private Long id;
    private String code;
    private String title;
    private String description;
    private Integer creditHours;
    private String trainerName;
    private Integer enrollmentCount;
    private Double averageGrade;
    private Double successRate;
}
