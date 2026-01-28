package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.repository.*;
import com.iit.trainingcenter.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AcademicSessionRepository sessionRepository;
    private final SpecialityRepository specialityRepository;
    private final StatsService statsService;

    /**
     * Admin Dashboard - Overview of system statistics
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Add counts to model
        model.addAttribute("totalCourses", courseRepository.count());
        model.addAttribute("totalStudents", studentRepository.count());
        model.addAttribute("totalTrainers", trainerRepository.count());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalEnrollments", enrollmentRepository.count());
        model.addAttribute("totalSessions", sessionRepository.count());
        model.addAttribute("totalSpecialities", specialityRepository.count());
        model.addAttribute("pendingCount", studentRepository.findByStudentGroupIsNull().size());

        // Advanced reporting stats from StatsService
        model.addAttribute("globalSuccessRate", statsService.getGlobalSuccessRate());
        model.addAttribute("popularCourses", statsService.getTopPopularCourses(5));

        // Get recent students (last 5)
        model.addAttribute("recentStudents", studentRepository.findAll().stream()
                .limit(5)
                .toList());

        return "admin/dashboard";
    }

    @GetMapping("/test")
    public String test() {
        return "admin/dashboard"; // Avoid returning string that isn't a view
    }
}