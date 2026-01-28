package com.iit.trainingcenter.controller.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    @org.springframework.beans.factory.annotation.Autowired
    private com.iit.trainingcenter.service.StudentService studentService;

    @org.springframework.beans.factory.annotation.Autowired
    private com.iit.trainingcenter.service.StatsService statsService;

    @GetMapping
    public String profile(Authentication authentication, Model model) {
        if (authentication != null) {
            String username = authentication.getName();
            model.addAttribute("username", username);

            boolean isStudent = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));

            if (isStudent) {
                try {
                    // Try to finding student by email (assuming email is username)
                    com.iit.trainingcenter.entity.Student student = studentService.getAllStudents().stream()
                            .filter(s -> s.getEmail().equals(username))
                            .findFirst().orElse(null);

                    if (student != null) {
                        model.addAttribute("student", student);
                        model.addAttribute("gpa", statsService.getStudentGPA(student.getId()));
                    }
                } catch (Exception e) {
                    // Log error or ignore
                }
            }
        }
        return "profile";
    }
}
