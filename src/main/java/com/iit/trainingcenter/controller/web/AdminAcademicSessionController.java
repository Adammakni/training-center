package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.AcademicSession;
import com.iit.trainingcenter.service.AcademicSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/sessions")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminAcademicSessionController {

    private final AcademicSessionService academicSessionService;

    @GetMapping
    public String listSessions(Model model) {
        model.addAttribute("sessions", academicSessionService.getAllSessions());
        return "admin/sessions/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("academicSession", new AcademicSession());
        return "admin/sessions/form";
    }

    @PostMapping
    public String createSession(@ModelAttribute("academicSession") AcademicSession session) {
        academicSessionService.createSession(session);
        return "redirect:/admin/sessions";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("academicSession", academicSessionService.getSessionById(id));
        return "admin/sessions/form";
    }

    @PostMapping("/update/{id}")
    public String updateSession(@PathVariable Long id, @ModelAttribute("academicSession") AcademicSession session) {
        // Ensure ID is set for update
        session.setId(id);
        academicSessionService.updateSession(id, session);
        return "redirect:/admin/sessions";
    }

    @GetMapping("/delete/{id}")
    public String deleteSession(@PathVariable Long id) {
        academicSessionService.deleteSession(id);
        return "redirect:/admin/sessions";
    }
}
