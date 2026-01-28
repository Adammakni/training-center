package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "enrollment")
@Getter
@Setter
@ToString(exclude = { "student", "course" })
@EqualsAndHashCode(exclude = { "student", "course" })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private LocalDate enrollmentDate;

    private LocalDate withdrawalDate;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(length = 20)
    private EnrollmentStatus status = EnrollmentStatus.ACTIVE;

    public enum EnrollmentStatus {
        ACTIVE, COMPLETED, WITHDRAWN, PENDING
    }
}
