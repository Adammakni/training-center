package com.iit.trainingcenter.controller.api;

import com.iit.trainingcenter.entity.Grade;
import com.iit.trainingcenter.service.GradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class GradeApiController {

    private final GradeService gradeService;

    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<Grade> assignGrade(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam Double value,
            @RequestParam(required = false) String assessment) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(gradeService.assignGrade(studentId, courseId, value, assessment));
    }

    @PutMapping("/{gradeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<Grade> updateGrade(
            @PathVariable Long gradeId,
            @RequestParam Double value) {
        return ResponseEntity.ok(gradeService.updateGrade(gradeId, value));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<?> getStudentGrades(@PathVariable Long studentId) {
        try {
            return ResponseEntity.ok(gradeService.getStudentGrades(studentId));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error fetching grades: " + e.getMessage()));
        }
    }

    @GetMapping("/student/{studentId}/average")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<Map<String, Object>> getStudentAverage(@PathVariable Long studentId) {
        try {
            Double average = gradeService.getStudentAverageGrade(studentId);
            return ResponseEntity.ok(Map.of("average", average != null ? average : 0.0));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error calculating average: " + e.getMessage()));
        }
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<List<Grade>> getCourseGrades(@PathVariable Long courseId) {
        return ResponseEntity.ok(gradeService.getCourseGrades(courseId));
    }

    @GetMapping("/course/{courseId}/average")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public ResponseEntity<Map<String, Object>> getCourseAverage(@PathVariable Long courseId) {
        Double average = gradeService.getCourseAverageGrade(courseId);
        Double successRate = gradeService.calculateSuccessRate(courseId);
        return ResponseEntity.ok(Map.of(
                "average", average != null ? average : 0.0,
                "successRate", successRate));
    }
}
