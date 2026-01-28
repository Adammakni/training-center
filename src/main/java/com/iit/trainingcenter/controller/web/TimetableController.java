package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.entity.Trainer;
import com.iit.trainingcenter.entity.User;
import com.iit.trainingcenter.service.CourseSessionsService;
import com.iit.trainingcenter.service.StudentService;
import com.iit.trainingcenter.service.TrainerService;
import com.iit.trainingcenter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/timetable")
@RequiredArgsConstructor
public class TimetableController {

    private final CourseSessionsService sessionsService;
    private final StudentService studentService;
    private final TrainerService trainerService;
    private final UserRepository userRepository;

    @GetMapping
    public String showMyTimetable(Authentication authentication, Model model) {
        if (authentication == null)
            return "redirect:/login";

        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRoles().contains(com.iit.trainingcenter.entity.Role.STUDENT)) {
            Student student = studentService.getStudentByUsername(username);
            if (student.getStudentGroup() != null) {
                model.addAttribute("sessions",
                        sessionsService.getUpcomingSessionsForGroup(student.getStudentGroup().getId()));
            }
            model.addAttribute("userType", "Student");
        } else if (user.getRoles().contains(com.iit.trainingcenter.entity.Role.TRAINER)) {
            Trainer trainer = trainerService.getTrainerByUsername(username);
            model.addAttribute("sessions", sessionsService.getUpcomingSessionsForTrainer(trainer.getId()));
            model.addAttribute("userType", "Trainer");
        }

        model.addAttribute("active", "timetable");
        return "timetable";
    }
}
