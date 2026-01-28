package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.Speciality;
import com.iit.trainingcenter.service.SpecialityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/specialities")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminSpecialityController {

    private final SpecialityService specialityService;

    @GetMapping
    public String listSpecialities(Model model) {
        model.addAttribute("specialities", specialityService.getAllSpecialities());
        return "admin/specialities/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("speciality", new Speciality());
        return "admin/specialities/form";
    }

    @PostMapping
    public String createSpeciality(@ModelAttribute Speciality speciality) {
        specialityService.createSpeciality(speciality);
        return "redirect:/admin/specialities";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("speciality", specialityService.getSpecialityById(id));
        return "admin/specialities/form";
    }

    @PostMapping("/update/{id}")
    public String updateSpeciality(@PathVariable Long id, @ModelAttribute Speciality specialityDetails) {
        specialityService.updateSpeciality(id, specialityDetails);
        return "redirect:/admin/specialities";
    }

    @GetMapping("/delete/{id}")
    public String deleteSpeciality(@PathVariable Long id) {
        specialityService.deleteSpeciality(id);
        return "redirect:/admin/specialities";
    }

    @GetMapping("/details/{id}")
    public String showSpecialityDetails(@PathVariable Long id, Model model) {
        Speciality speciality = specialityService.getSpecialityById(id);
        model.addAttribute("speciality", speciality);
        return "admin/specialities/details";
    }
}
