package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.entity.Grade;
import com.iit.trainingcenter.entity.Trainer;
import com.iit.trainingcenter.service.CourseService;
import com.iit.trainingcenter.service.GradeService;
import com.iit.trainingcenter.service.TrainerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/trainer")
@PreAuthorize("hasRole('TRAINER')")
@RequiredArgsConstructor
public class TrainerDashboardController {

    private final TrainerService trainerService;
    private final CourseService courseService;
    private final GradeService gradeService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        String username = authentication.getName();
        Trainer trainer = trainerService.getTrainerByUsername(username);

        // Get trainer's courses
        List<Course> courses = courseService.getCoursesByTrainer(trainer.getId());

        // Calculate total students across all courses
        int totalStudents = 0;
        for (Course course : courses) {
            totalStudents += courseService.getEnrollmentCount(course.getId());
        }

        // Get recent grades (limit to last 10)
        List<Grade> recentGrades = new java.util.ArrayList<>();
        for (Course course : courses) {
            List<Grade> courseGrades = gradeService.getCourseGrades(course.getId());
            recentGrades.addAll(courseGrades);
        }

        // Sort by graded date descending and limit to 10
        recentGrades.sort((g1, g2) -> {
            if (g1.getGradedDate() == null)
                return 1;
            if (g2.getGradedDate() == null)
                return -1;
            return g2.getGradedDate().compareTo(g1.getGradedDate());
        });

        if (recentGrades.size() > 10) {
            recentGrades = recentGrades.subList(0, 10);
        }

        // Calculate course statistics
        Map<Long, Map<String, Object>> courseStats = new HashMap<>();
        for (Course course : courses) {
            Map<String, Object> stats = new HashMap<>();
            stats.put("enrollmentCount", courseService.getEnrollmentCount(course.getId()));
            stats.put("averageGrade", gradeService.getCourseAverageGrade(course.getId()));
            stats.put("successRate", gradeService.calculateSuccessRate(course.getId()));
            courseStats.put(course.getId(), stats);
        }

        model.addAttribute("trainer", trainer);
        model.addAttribute("courses", courses);
        model.addAttribute("totalCourses", courses.size());
        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("recentGrades", recentGrades);
        model.addAttribute("courseStats", courseStats);

        return "trainer/dashboard";
    }
}
