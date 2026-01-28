package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.entity.Student;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/trainer/courses")
@PreAuthorize("hasRole('TRAINER')")
@RequiredArgsConstructor
public class TrainerCourseController {

    private final CourseService courseService;
    private final TrainerService trainerService;
    private final GradeService gradeService;

    /**
     * List all courses for the logged-in trainer
     */
    @GetMapping
    public String listCourses(Authentication authentication, Model model) {
        String username = authentication.getName();
        Trainer trainer = trainerService.getTrainerByUsername(username);

        List<Course> courses = courseService.getCoursesByTrainer(trainer.getId());

        // Add statistics for each course
        Map<Long, Map<String, Object>> courseStats = new HashMap<>();
        for (Course course : courses) {
            Map<String, Object> stats = new HashMap<>();
            stats.put("enrollmentCount", courseService.getEnrollmentCount(course.getId()));
            stats.put("averageGrade", gradeService.getCourseAverageGrade(course.getId()));
            stats.put("successRate", gradeService.calculateSuccessRate(course.getId()));
            courseStats.put(course.getId(), stats);
        }

        model.addAttribute("courses", courses);
        model.addAttribute("courseStats", courseStats);
        model.addAttribute("trainer", trainer);

        return "trainer/courses/list";
    }

    /**
     * View course details with enrolled students
     */
    @GetMapping("/{id}")
    public String viewCourseDetail(@PathVariable Long id, Authentication authentication, Model model) {
        String username = authentication.getName();
        Trainer trainer = trainerService.getTrainerByUsername(username);

        Course course = courseService.getCourseById(id);

        // Verify that this course belongs to the logged-in trainer
        if (!course.getTrainer().getId().equals(trainer.getId())) {
            return "redirect:/trainer/courses?error=unauthorized";
        }

        List<Student> students = courseService.getEnrolledStudents(id);

        // Get statistics
        Integer enrollmentCount = courseService.getEnrollmentCount(id);
        Double averageGrade = gradeService.getCourseAverageGrade(id);
        Double successRate = gradeService.calculateSuccessRate(id);

        model.addAttribute("course", course);
        model.addAttribute("students", students);
        model.addAttribute("enrollmentCount", enrollmentCount);
        model.addAttribute("averageGrade", averageGrade);
        model.addAttribute("successRate", successRate);

        return "trainer/courses/detail";
    }
}
