package com.iit.trainingcenter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseStudentDTO {

    private Long studentId;
    private String firstName;
    private String lastName;
    private String email;
    private String enrollmentStatus;
    private Double averageGrade;
    private List<GradeDTO> grades;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
