package com.iit.trainingcenter.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeDTO {

    private Long id;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private String studentName;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    private String courseTitle;

    @NotNull(message = "Grade value is required")
    @DecimalMin(value = "0.0", message = "Grade must be at least 0")
    @DecimalMax(value = "20.0", message = "Grade must not exceed 20")
    private Double value;

    @NotNull(message = "Assessment type is required")
    private String assessment;

    private LocalDate gradedDate;

    private Boolean passed;

    public Boolean isPassed() {
        return value != null && value >= 10.0;
    }
}
