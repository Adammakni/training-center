package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.service.StudentService;
import com.iit.trainingcenter.service.SpecialityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/students")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminStudentController {

    private final StudentService studentService;
    private final SpecialityService specialityService;
    private final com.iit.trainingcenter.service.StatsService statsService;

    @GetMapping
    public String listStudents(Model model) {
        List<Student> students = studentService.getAllStudents();
        return populateListModel(model, students);
    }

    @GetMapping("/search")
    public String searchStudents(@RequestParam String keyword, Model model) {
        List<Student> students = studentService.searchStudents(keyword);
        return populateListModel(model, students);
    }

    private String populateListModel(Model model, List<Student> students) {
        model.addAttribute("students", students);

        java.util.Map<Long, Double> gpas = students.stream()
                .collect(Collectors.toMap(Student::getId, s -> statsService.getStudentGPA(s.getId())));
        model.addAttribute("gpas", gpas);

        long waitingCount = students.stream().filter(s -> s.getStudentGroup() == null).count();
        long assignedCount = students.size() - waitingCount;
        double avgGpa = gpas.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

        model.addAttribute("waitingCount", waitingCount);
        model.addAttribute("assignedCount", assignedCount);
        model.addAttribute("avgGpa", avgGpa);
        model.addAttribute("totalCount", students.size());

        return "admin/students/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("specialities", specialityService.getAllSpecialities());
        return "admin/students/form";
    }

    @PostMapping
    public String createStudent(@ModelAttribute Student student) {
        student.setEnrollmentDate(LocalDate.now());
        studentService.createStudent(student);
        return "redirect:/admin/students";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.getStudentById(id));
        model.addAttribute("specialities", specialityService.getAllSpecialities());
        return "admin/students/form";
    }

    @PostMapping("/update/{id}")
    public String updateStudent(@PathVariable Long id, @ModelAttribute Student student) {
        studentService.updateStudent(id, student);
        return "redirect:/admin/students";
    }

    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return "redirect:/admin/students";
    }

    @GetMapping("/details/{id}")
    public String showStudentDetails(@PathVariable Long id, Model model) {
        Student student = studentService.getStudentById(id);
        model.addAttribute("student", student);
        model.addAttribute("enrollments", student.getEnrollments());
        model.addAttribute("gpa", statsService.getStudentGPA(id));
        return "admin/students/details";
    }
}
