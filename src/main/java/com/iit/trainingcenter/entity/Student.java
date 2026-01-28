package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.Set;

@Entity
@Table(name = "students")
@Getter
@Setter
@ToString(exclude = { "enrollments", "grades", "user", "speciality", "studentGroup" })
@EqualsAndHashCode(exclude = { "enrollments", "grades", "user", "speciality", "studentGroup" })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String matricule;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    private LocalDate enrollmentDate;

    @ManyToOne
    @JoinColumn(name = "speciality_id")
    private Speciality speciality;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private StudentGroup studentGroup;

    @OneToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Enrollment> enrollments = new java.util.HashSet<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Grade> grades = new java.util.HashSet<>();

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
