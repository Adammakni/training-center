package com.iit.trainingcenter.controller.api;

import com.iit.trainingcenter.entity.Enrollment;
import com.iit.trainingcenter.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscriptions")
@RequiredArgsConstructor
public class EnrollmentApiController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/enroll/{studentId}/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<Enrollment> enrollStudent(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enrollStudent(studentId, courseId));
    }

    @DeleteMapping("/withdraw/{enrollmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<Void> withdrawStudent(@PathVariable Long enrollmentId) {
        enrollmentService.withdrawStudent(enrollmentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<?> getStudentEnrollments(@PathVariable Long studentId) {
        try {
            return ResponseEntity.ok(enrollmentService.getStudentEnrollments(studentId));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(java.util.Map.of("error", "Error fetching enrollments: " + e.getMessage(),
                            "details", e.getClass().getName()));
        }
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<List<Enrollment>> getCourseEnrollments(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getCourseEnrollments(courseId));
    }

    @GetMapping("/course/{courseId}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<List<Enrollment>> getActiveEnrollments(@PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getActiveEnrollmentsByCourse(courseId));
    }
}
