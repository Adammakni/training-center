package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.Set;

@Entity
@Table(name = "academic_sessions")
@Getter
@Setter
@ToString(exclude = "courses")
@EqualsAndHashCode(exclude = "courses")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code; // "2025-S1", "2025-S2"

    @Column(nullable = false)
    private String name; // "2024-2025 Semester 1"

    private LocalDate startDate;
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private SessionStatus status = SessionStatus.PLANNING;

    @OneToMany(mappedBy = "academicSession")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Course> courses = new java.util.HashSet<>();

    public enum SessionStatus {
        PLANNING, ONGOING, COMPLETED, ARCHIVED
    }
}
