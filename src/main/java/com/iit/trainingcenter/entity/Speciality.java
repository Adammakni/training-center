package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Table(name = "specialities")
@Getter
@Setter
@ToString(exclude = { "students", "courses" })
@EqualsAndHashCode(exclude = { "students", "courses" })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Speciality {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(nullable = false)
    private String name; // "Informatique", "Réseaux", "IA"

    private String description;

    @OneToMany(mappedBy = "speciality")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Student> students = new java.util.HashSet<>();

    @ManyToMany(mappedBy = "specialities")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Course> courses = new java.util.HashSet<>();
}
