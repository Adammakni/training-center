package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Table(name = "courses")
@Getter
@Setter
@ToString(exclude = { "enrollments", "studentGroups", "grades", "courseSessions", "specialities" })
@EqualsAndHashCode(exclude = { "enrollments", "studentGroups", "grades", "courseSessions", "specialities" })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String title;

    private String description;

    private Integer creditHours;

    @ManyToOne
    @JoinColumn(name = "trainer_id", nullable = false)
    private Trainer trainer;

    @ManyToOne
    @JoinColumn(name = "session_id")
    private AcademicSession academicSession;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Enrollment> enrollments = new java.util.HashSet<>();

    @ManyToMany
    @JoinTable(name = "course_group", joinColumns = @JoinColumn(name = "course_id"), inverseJoinColumns = @JoinColumn(name = "group_id"))
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<StudentGroup> studentGroups = new java.util.HashSet<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Grade> grades = new java.util.HashSet<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<CourseSessions> courseSessions = new java.util.HashSet<>();

    @ManyToMany
    @JoinTable(name = "course_speciality", joinColumns = @JoinColumn(name = "course_id"), inverseJoinColumns = @JoinColumn(name = "speciality_id"))
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Speciality> specialities = new java.util.HashSet<>();
}
