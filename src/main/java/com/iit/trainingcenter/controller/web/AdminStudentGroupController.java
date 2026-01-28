package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.StudentGroup;
import com.iit.trainingcenter.service.StudentGroupService;
import com.iit.trainingcenter.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/groups")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminStudentGroupController {

    private final StudentGroupService studentGroupService;
    private final CourseService courseService;

    @GetMapping
    public String listGroups(Model model) {
        model.addAttribute("groups", studentGroupService.getAllGroups());
        return "admin/groups/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("group", new StudentGroup());
        model.addAttribute("allCourses", courseService.getAllCourses());
        return "admin/groups/form";
    }

    @PostMapping
    public String createGroup(@ModelAttribute StudentGroup group) {
        studentGroupService.createGroup(group);
        return "redirect:/admin/groups";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("group", studentGroupService.getGroupById(id));
        model.addAttribute("allCourses", courseService.getAllCourses());
        return "admin/groups/form";
    }

    @PostMapping("/update/{id}")
    public String updateGroup(@PathVariable Long id, @ModelAttribute StudentGroup groupDetails) {
        studentGroupService.updateGroup(id, groupDetails);
        return "redirect:/admin/groups";
    }

    @GetMapping("/delete/{id}")
    public String deleteGroup(@PathVariable Long id) {
        studentGroupService.deleteGroup(id);
        return "redirect:/admin/groups";
    }

    @GetMapping("/details/{id}")
    public String showGroupDetails(@PathVariable Long id, Model model) {
        StudentGroup group = studentGroupService.getGroupById(id);
        model.addAttribute("group", group);
        model.addAttribute("students", group.getStudents());
        return "admin/groups/details";
    }
}
