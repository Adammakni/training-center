package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.service.DataSeedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/seed")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminDataSeedController {

    private final DataSeedService dataSeedService;

    @PostMapping("/run")
    public String runSeed(RedirectAttributes redirectAttributes) {
        try {
            dataSeedService.seedData();
            redirectAttributes.addFlashAttribute("successMessage",
                    "🚀 Database seeded successfully with Tunisian test data!");
        } catch (Exception e) {
            log.error("❌ Seeding failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Error seeding data: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
}
