package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Table(name = "student_groups")
@Getter
@Setter
@ToString(exclude = { "students", "courses" })
@EqualsAndHashCode(exclude = { "students", "courses" })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code; // "TP1", "TP2"

    @Column(nullable = false)
    private String name;

    private Integer capacity;

    @OneToMany(mappedBy = "studentGroup")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Student> students = new java.util.HashSet<>();

    @ManyToMany(mappedBy = "studentGroups")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Course> courses = new java.util.HashSet<>();
}
