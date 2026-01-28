package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.dto.TrainerRegistrationDTO;
import com.iit.trainingcenter.entity.Trainer;
import com.iit.trainingcenter.service.TrainerService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/trainers")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminTrainerController {

    private final TrainerService trainerService;

    @GetMapping
    public String listTrainers(Model model) {
        java.util.List<Trainer> trainers = trainerService.getAllTrainers();
        return populateListModel(model, trainers);
    }

    private String populateListModel(Model model, java.util.List<Trainer> trainers) {
        model.addAttribute("trainers", trainers);

        long specialtyCount = trainers.stream()
                .map(Trainer::getSpeciality)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .count();

        model.addAttribute("specialtyCount", specialtyCount);
        model.addAttribute("totalCount", trainers.size());

        return "admin/trainers/list";
    }

    @GetMapping("/new")
    public String newTrainerForm(Model model) {
        model.addAttribute("trainer", new TrainerRegistrationDTO());
        return "admin/trainers/form";
    }

    @PostMapping("/save")
    public String saveTrainer(@ModelAttribute("trainer") TrainerRegistrationDTO trainerDTO,
            RedirectAttributes attributes) {
        try {
            trainerService.registerTrainer(trainerDTO);
            attributes.addFlashAttribute("message", "Trainer created successfully!");
            attributes.addFlashAttribute("type", "success");
        } catch (Exception e) {
            attributes.addFlashAttribute("message", "Error creating trainer: " + e.getMessage());
            attributes.addFlashAttribute("type", "danger");
        }
        return "redirect:/admin/trainers";
    }

    @GetMapping("/edit/{id}")
    public String editTrainerForm(@PathVariable Long id, Model model) {
        try {
            Trainer trainer = trainerService.getTrainerById(id);
            model.addAttribute("trainer", trainer);
            return "admin/trainers/form";
        } catch (Exception e) {
            return "redirect:/admin/trainers";
        }
    }

    @PostMapping("/update/{id}")
    public String updateTrainer(@PathVariable Long id, @ModelAttribute Trainer trainer,
            RedirectAttributes attributes) {
        try {
            trainerService.updateTrainer(id, trainer);
            attributes.addFlashAttribute("message", "Trainer updated successfully!");
            attributes.addFlashAttribute("type", "success");
        } catch (Exception e) {
            attributes.addFlashAttribute("message", "Error updating trainer: " + e.getMessage());
            attributes.addFlashAttribute("type", "danger");
        }
        return "redirect:/admin/trainers";
    }

    @GetMapping("/delete/{id}")
    public String deleteTrainer(@PathVariable Long id, RedirectAttributes attributes) {
        try {
            trainerService.deleteTrainer(id);
            attributes.addFlashAttribute("message", "Trainer and associated user account deleted successfully!");
            attributes.addFlashAttribute("type", "success");
        } catch (Exception e) {
            attributes.addFlashAttribute("message", "Error deleting trainer: " + e.getMessage());
            attributes.addFlashAttribute("type", "danger");
        }
        return "redirect:/admin/trainers";
    }

    @GetMapping("/search")
    public String searchTrainers(@RequestParam String keyword, Model model) {
        java.util.List<Trainer> trainers = trainerService.searchTrainers(keyword);
        return populateListModel(model, trainers);
    }

    @GetMapping("/details/{id}")
    public String showTrainerDetails(@PathVariable Long id, Model model) {
        Trainer trainer = trainerService.getTrainerById(id);
        model.addAttribute("trainer", trainer);
        return "admin/trainers/details";
    }
}