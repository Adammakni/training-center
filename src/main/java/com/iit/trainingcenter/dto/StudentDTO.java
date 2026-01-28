package com.iit.trainingcenter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentDTO {
    private Long id;
    private String matricule;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate enrollmentDate;
    private String speciality;
    private String group;
    private Integer enrolledCoursesCount;
    private Double averageGrade;
}
