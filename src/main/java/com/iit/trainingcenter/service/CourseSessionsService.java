package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.entity.CourseSessions;
import com.iit.trainingcenter.entity.Trainer;
import com.iit.trainingcenter.repository.CourseSessionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseSessionsService {

    private final CourseSessionsRepository sessionRepository;

    public List<CourseSessions> getSessionsByCourseId(Long courseId) {
        return sessionRepository.findByCourseId(courseId);
    }

    public List<CourseSessions> getAllSessions() {
        return sessionRepository.findAll();
    }

    public CourseSessions createSession(CourseSessions session) {
        validateSession(session);
        return sessionRepository.save(session);
    }

    public void deleteSession(Long id) {
        sessionRepository.deleteById(id);
    }

    private void validateSession(CourseSessions session) {
        // 1. Check Date Validity
        if (session.getEndTime().isBefore(session.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        Course course = session.getCourse();
        if (course == null) {
            throw new IllegalArgumentException("Session must be assigned to a course");
        }

        Trainer trainer = course.getTrainer();
        LocalDateTime start = session.getStartTime();
        LocalDateTime end = session.getEndTime();
        String room = session.getRoom();

        // 2. Check Trainer Availability
        // Find existing sessions for this trainer in the same time window
        // Note: A real app would need a custom repository query for overlaps.
        // For this prototype, we will iterate (simplified) or assume we add a repo
        // method.
        // Let's rely on repository methods for efficiency.

        // Use ID -1 if new, to avoid excluding null
        Long excludedId = session.getId() != null ? session.getId() : -1L;

        List<CourseSessions> overlappingTrainerSessions = sessionRepository.findOverlappingSessionsForTrainer(
                trainer.getId(), start, end, excludedId);

        if (!overlappingTrainerSessions.isEmpty()) {
            throw new IllegalStateException(
                    "Trainer " + trainer.getFullName() + " is already booked for another session at this time.");
        }

        // 3. Check Room Availability
        List<CourseSessions> overlappingRoomSessions = sessionRepository.findOverlappingSessionsForRoom(
                room, start, end, excludedId);

        if (!overlappingRoomSessions.isEmpty()) {
            throw new IllegalStateException("Room " + room + " is already occupied at this time.");
        }

        // 4. Check Group Availability
        if (course.getStudentGroups() != null && !course.getStudentGroups().isEmpty()) {
            java.util.List<Long> groupIds = course.getStudentGroups().stream()
                    .map(com.iit.trainingcenter.entity.StudentGroup::getId)
                    .toList();
            List<CourseSessions> overlappingGroupSessions = sessionRepository.findOverlappingSessionsForGroups(
                    groupIds, start, end, excludedId);

            if (!overlappingGroupSessions.isEmpty()) {
                String conflictingGroupNames = overlappingGroupSessions.stream()
                        .flatMap(s -> s.getCourse().getStudentGroups().stream())
                        .filter(g -> groupIds.contains(g.getId()))
                        .map(com.iit.trainingcenter.entity.StudentGroup::getName)
                        .distinct()
                        .collect(java.util.stream.Collectors.joining(", "));
                throw new IllegalStateException("One or more target groups (" + conflictingGroupNames
                        + ") already have another session scheduled at this time.");
            }
        }

        // 5. Check Individual Student Availability (Comprehensive)
        java.util.Set<Long> studentIds = new java.util.HashSet<>();
        // Add students from groups
        if (course.getStudentGroups() != null) {
            course.getStudentGroups().forEach(g -> {
                if (g.getStudents() != null) {
                    g.getStudents().forEach(s -> studentIds.add(s.getId()));
                }
            });
        }
        // Add students from individual enrollments
        if (course.getEnrollments() != null) {
            course.getEnrollments().stream()
                    .filter(e -> "ACTIVE".equals(e.getStatus().name()))
                    .forEach(e -> studentIds.add(e.getStudent().getId()));
        }

        if (!studentIds.isEmpty()) {
            List<CourseSessions> overlappingStudentSessions = sessionRepository.findOverlappingSessionsForStudents(
                    studentIds, start, end, excludedId);

            if (!overlappingStudentSessions.isEmpty()) {
                // To minimize noise, we just notify that there's a conflict
                throw new IllegalStateException(
                        "One or more students assigned to this course are already attending another session at this time.");
            }
        }
    }

    public List<CourseSessions> getUpcomingSessionsForGroup(Long groupId) {
        return sessionRepository.findUpcomingSessionsForGroup(groupId, LocalDateTime.now());
    }

    public List<CourseSessions> getUpcomingSessionsForTrainer(Long trainerId) {
        return sessionRepository.findUpcomingSessionsForTrainer(trainerId, LocalDateTime.now());
    }
}
