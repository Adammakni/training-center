package com.iit.trainingcenter.controller.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication != null) {
            // Check if user has TRAINER role
            boolean isTrainer = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_TRAINER"));

            if (isTrainer) {
                return "redirect:/trainer/dashboard";
            }

            // Check if user has ADMIN role
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (isAdmin) {
                return "redirect:/admin/dashboard";
            }

            model.addAttribute("username", authentication.getName());
            var authorities = authentication.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .toList();
            model.addAttribute("roles", authorities);
        }
        return "dashboard";
    }
}
