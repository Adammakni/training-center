package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/courses")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminCourseController {

    private final CourseService courseService;
    private final TrainerService trainerService;
    private final AcademicSessionService academicSessionService;
    private final StudentGroupService groupService;
    private final SpecialityService specialityService;
    private final StatsService statsService;

    @GetMapping
    public String listCourses(Model model) {
        List<Course> courses = courseService.getAllCourses();
        return populateListModel(model, courses);
    }

    private String populateListModel(Model model, List<Course> courses) {
        model.addAttribute("courses", courses);

        Map<Long, Double> successRates = courses.stream()
                .collect(Collectors.toMap(
                        Course::getId,
                        c -> (Double) statsService.getCourseSuccessRate(c.getId()).get("rate")));
        model.addAttribute("successRates", successRates);

        long sessionCount = courses.stream()
                .map(Course::getAcademicSession)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .count();
        double avgSuccess = successRates.values().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        model.addAttribute("sessionCount", sessionCount);
        model.addAttribute("avgSuccess", avgSuccess);
        model.addAttribute("totalCount", courses.size());

        return "admin/courses/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("trainers", trainerService.getAllTrainers());
        model.addAttribute("sessions", academicSessionService.getAllSessions());
        model.addAttribute("groups", groupService.getAllGroups());
        model.addAttribute("specialities", specialityService.getAllSpecialities());
        return "admin/courses/form";
    }

    @PostMapping
    public String createCourse(@ModelAttribute Course course,
            @RequestParam(value = "selectedGroups", required = false) List<Long> groupIds,
            @RequestParam(value = "selectedSpecialities", required = false) List<Long> specialityIds) {
        if (groupIds != null) {
            course.setStudentGroups(groupIds.stream()
                    .map(groupService::getGroupById)
                    .collect(Collectors.toSet()));
        }
        if (specialityIds != null) {
            course.setSpecialities(specialityIds.stream()
                    .map(specialityService::getSpecialityById)
                    .collect(Collectors.toSet()));
        }
        courseService.createCourse(course);
        return "redirect:/admin/courses";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("course", courseService.getCourseById(id));
        model.addAttribute("trainers", trainerService.getAllTrainers());
        model.addAttribute("sessions", academicSessionService.getAllSessions());
        model.addAttribute("groups", groupService.getAllGroups());
        model.addAttribute("specialities", specialityService.getAllSpecialities());
        return "admin/courses/form";
    }

    @PostMapping("/update/{id}")
    public String updateCourse(@PathVariable Long id, @ModelAttribute Course course,
            @RequestParam(value = "selectedGroups", required = false) List<Long> groupIds,
            @RequestParam(value = "selectedSpecialities", required = false) List<Long> specialityIds) {
        if (groupIds != null) {
            course.setStudentGroups(groupIds.stream()
                    .map(groupService::getGroupById)
                    .collect(Collectors.toSet()));
        } else {
            course.setStudentGroups(new HashSet<>());
        }

        if (specialityIds != null) {
            course.setSpecialities(specialityIds.stream()
                    .map(specialityService::getSpecialityById)
                    .collect(Collectors.toSet()));
        } else {
            course.setSpecialities(new HashSet<>());
        }

        courseService.updateCourse(id, course);
        return "redirect:/admin/courses";
    }

    @GetMapping("/delete/{id}")
    public String deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "redirect:/admin/courses";
    }

    @GetMapping("/details/{id}")
    public String showCourseDetails(@PathVariable Long id, Model model) {
        Course course = courseService.getCourseById(id);
        model.addAttribute("course", course);
        model.addAttribute("students", courseService.getEnrolledStudents(id));
        model.addAttribute("stats", statsService.getCourseSuccessRate(id));
        return "admin/courses/details";
    }
}
