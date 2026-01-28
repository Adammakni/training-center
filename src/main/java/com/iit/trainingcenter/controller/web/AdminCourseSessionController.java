package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.CourseSessions;
import com.iit.trainingcenter.service.CourseService;
import com.iit.trainingcenter.service.CourseSessionsService;
import com.iit.trainingcenter.dto.CalendarEventDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/admin/course-sessions")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminCourseSessionController {

    private final CourseSessionsService sessionsService;
    private final CourseService courseService;

    @GetMapping
    public String listAllSessions(Model model) {
        model.addAttribute("sessions", sessionsService.getAllSessions());
        return "admin/sessions/course_sessions_all";
    }

    @GetMapping("/calendar")
    public String showCalendar(Model model) {
        model.addAttribute("active", "calendar");
        return "admin/sessions/calendar";
    }

    @GetMapping("/api/events")
    @ResponseBody
    public List<CalendarEventDTO> listEvents() {
        return sessionsService.getAllSessions().stream()
                .map(s -> CalendarEventDTO.builder()
                        .id(String.valueOf(s.getId()))
                        .title(s.getCourse().getCode() + ": " + s.getCourse().getTitle())
                        .start(s.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .end(s.getEndTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .room(s.getRoom())
                        .trainer(s.getCourse().getTrainer() != null ? s.getCourse().getTrainer().getFullName() : "N/A")
                        .courseCode(s.getCourse().getCode())
                        .color(s.getCourse().getTrainer() != null ? "#4361ee" : "#f72585")
                        .build())
                .collect(Collectors.toList());
    }

    // View sessions for a specific course
    @GetMapping("/course/{courseId}")
    public String listCourseSessions(@PathVariable Long courseId, Model model) {
        model.addAttribute("course", courseService.getCourseById(courseId));
        model.addAttribute("sessions", sessionsService.getSessionsByCourseId(courseId));
        return "admin/sessions/course_sessions";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long courseId, Model model) {
        CourseSessions session = new CourseSessions();
        if (courseId != null) {
            session.setCourse(courseService.getCourseById(courseId));
        }
        model.addAttribute("courseSession", session);
        model.addAttribute("courses", courseService.getAllCourses());
        return "admin/sessions/course_session_form";
    }

    @PostMapping
    public String createSession(@ModelAttribute("courseSession") CourseSessions session,
            RedirectAttributes redirectAttributes) {
        try {
            sessionsService.createSession(session);
            redirectAttributes.addFlashAttribute("successMessage", "Session scheduled successfully!");
            if (session.getCourse() != null) {
                return "redirect:/admin/course-sessions/course/" + session.getCourse().getId();
            }
            return "redirect:/admin/course-sessions";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            String redirectUrl = "/admin/course-sessions/new";
            if (session != null && session.getCourse() != null) {
                redirectUrl += "?courseId=" + session.getCourse().getId();
            }
            return "redirect:" + redirectUrl;
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteSession(@PathVariable Long id, @RequestParam Long courseId) {
        sessionsService.deleteSession(id);
        return "redirect:/admin/course-sessions/course/" + courseId;
    }
}
