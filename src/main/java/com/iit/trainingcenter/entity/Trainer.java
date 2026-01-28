package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.Set;

@Entity
@Table(name = "trainers")
@Getter
@Setter
@ToString(exclude = { "courses", "user" })
@EqualsAndHashCode(exclude = { "courses", "user" })
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trainer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String speciality;

    @OneToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "trainer")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Builder.Default
    private Set<Course> courses = new java.util.HashSet<>();

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
