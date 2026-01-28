package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.entity.Role;
import com.iit.trainingcenter.entity.Grade;
import com.iit.trainingcenter.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;

    public Map<String, Object> getGlobalStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", studentRepository.count());
        stats.put("totalCourses", courseRepository.count());
        stats.put("totalEnrollments", enrollmentRepository.count());

        stats.put("topCourses", getTopPopularCourses(5));
        return stats;
    }

    public Double getStudentGPA(Long studentId) {
        Double avg = gradeRepository.getStudentAverageGrade(studentId);
        return avg != null ? avg : 0.0;
    }

    public Map<String, Double> getCourseSuccessRate(Long courseId) {
        List<Grade> grades = gradeRepository.findByCourseId(courseId);
        if (grades.isEmpty())
            return Map.of("rate", 0.0, "average", 0.0);

        long passed = grades.stream().filter(g -> g.getValue() >= 10.0).count();
        double average = grades.stream().mapToDouble(Grade::getValue).average()
                .orElse(0.0);

        return Map.of(
                "rate", (double) passed / grades.size() * 100.0,
                "average", average);
    }

    public Double getGlobalSuccessRate() {
        List<Grade> allGrades = gradeRepository.findAll();
        if (allGrades.isEmpty())
            return 0.0;
        long passed = allGrades.stream().filter(g -> g.getValue() >= 10.0).count();
        return (double) passed / allGrades.size() * 100.0;
    }

    public List<Map<String, Object>> getTopPopularCourses(int limit) {
        return courseRepository.findAll().stream()
                .map(c -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("title", c.getTitle());
                    map.put("code", c.getCode());
                    Integer count = enrollmentRepository.getActiveEnrollmentCount(c.getId());
                    map.put("enrollments", count != null ? count : 0);
                    return map;
                })
                .sorted((a, b) -> ((Integer) b.get("enrollments")).compareTo((Integer) a.get("enrollments")))
                .limit(limit)
                .collect(Collectors.toList());
    }
}
