package com.iit.trainingcenter.controller.api;

import com.iit.trainingcenter.entity.CourseSessions;
import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.repository.CourseSessionsRepository;
import com.iit.trainingcenter.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class ScheduleApiController {

    private final CourseSessionsRepository sessionsRepository;
    private final StudentRepository studentRepository;
    private final com.iit.trainingcenter.repository.TrainerRepository trainerRepository;

    @GetMapping
    public ResponseEntity<?> getMySchedule(@AuthenticationPrincipal UserDetails userDetails) {
        boolean isTrainer = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TRAINER"));

        if (isTrainer) {
            var trainer = trainerRepository.findByUserUsername(userDetails.getUsername())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Trainer not found for user: " + userDetails.getUsername()));

            // Fetch ALL sessions (passed and upcoming) for the calendar
            List<CourseSessions> sessions = sessionsRepository.findAllSessionsForTrainer(trainer.getId());
            return ResponseEntity.ok(sessions);
        }

        Student student = studentRepository.findByUserUsername(userDetails.getUsername())
                .orElseThrow(
                        () -> new NoSuchElementException("Student not found for user: " + userDetails.getUsername()));

        List<CourseSessions> sessions = sessionsRepository.findSessionsByStudentId(student.getId());
        return ResponseEntity.ok(sessions);
    }
}
