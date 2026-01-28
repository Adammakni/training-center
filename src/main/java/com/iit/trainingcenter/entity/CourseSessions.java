package com.iit.trainingcenter.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "course_sessions")
@Getter
@Setter
@ToString(exclude = "course")
@EqualsAndHashCode(exclude = "course")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseSessions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private String room;

    private String topic;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SessionStatus status = SessionStatus.SCHEDULED;

    public enum SessionStatus {
        SCHEDULED, ONGOING, COMPLETED, CANCELLED
    }
}
