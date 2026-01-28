package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.dto.GradeDTO;
import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.entity.Grade;
import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.entity.Trainer;
import com.iit.trainingcenter.service.CourseService;
import com.iit.trainingcenter.service.GradeService;
import com.iit.trainingcenter.service.TrainerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/trainer/grades")
@PreAuthorize("hasRole('TRAINER')")
@RequiredArgsConstructor
public class TrainerGradeController {

    private final GradeService gradeService;
    private final CourseService courseService;
    private final TrainerService trainerService;

    /**
     * List all grades for a specific course
     */
    @GetMapping("/course/{courseId}")
    public String listGradesByCourse(@PathVariable Long courseId, Authentication authentication, Model model) {
        String username = authentication.getName();
        Trainer trainer = trainerService.getTrainerByUsername(username);

        Course course = courseService.getCourseById(courseId);

        // Verify that this course belongs to the logged-in trainer
        if (!course.getTrainer().getId().equals(trainer.getId())) {
            return "redirect:/trainer/courses?error=unauthorized";
        }

        List<Grade> grades = gradeService.getCourseGrades(courseId);
        List<Student> students = courseService.getEnrolledStudents(courseId);

        model.addAttribute("course", course);
        model.addAttribute("grades", grades);
        model.addAttribute("students", students);

        return "trainer/grades/list";
    }

    /**
     * Show grade assignment form
     */
    @GetMapping("/assign")
    public String showAssignForm(@RequestParam Long courseId, Authentication authentication, Model model) {
        String username = authentication.getName();
        Trainer trainer = trainerService.getTrainerByUsername(username);

        Course course = courseService.getCourseById(courseId);

        // Verify that this course belongs to the logged-in trainer
        if (!course.getTrainer().getId().equals(trainer.getId())) {
            return "redirect:/trainer/courses?error=unauthorized";
        }

        List<Student> students = courseService.getEnrolledStudents(courseId);

        GradeDTO gradeDTO = new GradeDTO();
        gradeDTO.setCourseId(courseId);

        model.addAttribute("gradeDTO", gradeDTO);
        model.addAttribute("course", course);
        model.addAttribute("students", students);

        return "trainer/grades/form";
    }

    /**
     * Assign grade to student
     */
    @PostMapping("/assign")
    public String assignGrade(@Valid @ModelAttribute("gradeDTO") GradeDTO gradeDTO,
            BindingResult result,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            String username = authentication.getName();
            Trainer trainer = trainerService.getTrainerByUsername(username);

            Course course = courseService.getCourseById(gradeDTO.getCourseId());
            List<Student> students = courseService.getEnrolledStudents(gradeDTO.getCourseId());

            model.addAttribute("course", course);
            model.addAttribute("students", students);
            return "trainer/grades/form";
        }

        try {
            gradeService.assignGradeWithValidation(
                    gradeDTO.getStudentId(),
                    gradeDTO.getCourseId(),
                    gradeDTO.getValue(),
                    gradeDTO.getAssessment());

            redirectAttributes.addFlashAttribute("success", "Grade assigned successfully!");
            return "redirect:/trainer/grades/course/" + gradeDTO.getCourseId();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error assigning grade: " + e.getMessage());
            return "redirect:/trainer/grades/assign?courseId=" + gradeDTO.getCourseId();
        }
    }

    /**
     * Show edit grade form
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Authentication authentication, Model model) {
        String username = authentication.getName();
        Trainer trainer = trainerService.getTrainerByUsername(username);

        Grade grade = gradeService.getGradeById(id);
        Course course = grade.getCourse();

        // Verify that this course belongs to the logged-in trainer
        if (!course.getTrainer().getId().equals(trainer.getId())) {
            return "redirect:/trainer/courses?error=unauthorized";
        }

        GradeDTO gradeDTO = GradeDTO.builder()
                .id(grade.getId())
                .studentId(grade.getStudent().getId())
                .studentName(grade.getStudent().getFullName())
                .courseId(course.getId())
                .courseTitle(course.getTitle())
                .value(grade.getValue())
                .assessment(grade.getAssessment())
                .gradedDate(grade.getGradedDate())
                .build();

        model.addAttribute("gradeDTO", gradeDTO);
        model.addAttribute("course", course);
        model.addAttribute("isEdit", true);

        return "trainer/grades/form";
    }

    /**
     * Update grade
     */
    @PostMapping("/{id}/update")
    public String updateGrade(@PathVariable Long id,
            @Valid @ModelAttribute("gradeDTO") GradeDTO gradeDTO,
            BindingResult result,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            Grade grade = gradeService.getGradeById(id);
            model.addAttribute("course", grade.getCourse());
            model.addAttribute("isEdit", true);
            return "trainer/grades/form";
        }

        try {
            gradeService.updateGradeWithValidation(id, gradeDTO.getValue());
            redirectAttributes.addFlashAttribute("success", "Grade updated successfully!");
            return "redirect:/trainer/grades/course/" + gradeDTO.getCourseId();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating grade: " + e.getMessage());
            return "redirect:/trainer/grades/" + id + "/edit";
        }
    }

    /**
     * Delete grade
     */
    @PostMapping("/{id}/delete")
    public String deleteGrade(@PathVariable Long id,
            @RequestParam Long courseId,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        String username = authentication.getName();
        Trainer trainer = trainerService.getTrainerByUsername(username);

        Grade grade = gradeService.getGradeById(id);

        // Verify that this course belongs to the logged-in trainer
        if (!grade.getCourse().getTrainer().getId().equals(trainer.getId())) {
            redirectAttributes.addFlashAttribute("error", "Unauthorized access");
            return "redirect:/trainer/courses";
        }

        try {
            gradeService.deleteGrade(id);
            redirectAttributes.addFlashAttribute("success", "Grade deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting grade: " + e.getMessage());
        }

        return "redirect:/trainer/grades/course/" + courseId;
    }
}
