package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "grades")
@Getter
@Setter
@ToString(exclude = { "student", "course" })
@EqualsAndHashCode(exclude = { "student", "course" })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "grade_value", nullable = false)
    private Double value;

    private String assessment; // "Midterm", "Final", "Assignment"

    private LocalDate gradedDate;

    public boolean isPassed() {
        return value >= 10.0; // Assuming 10 is passing grade
    }
}
