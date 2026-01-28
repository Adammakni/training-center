package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes attributes) {
        try {
            // Note: In a real system, we might want to check if the user being deleted
            // is the current logged-in admin or the last admin.
            // For now, we perform a simple deletion.
            // However, due to foreign key constraints, deleting a user record directly
            // might fail if it's linked to a Student or Trainer without a back-reference
            // cascade.
            // It's safer to delete via Student/Trainer service if they exist.

            // For simplicity in this requirement, we delete the user.
            // If the user is a student or trainer, the student/trainer record should be
            // handled based on database constraints (On Delete Cascade or manual cleanup).

            // To be safe, we'll suggest deleting via Student/Trainer lists if they are
            // linked.
            userService.deleteUser(id);
            attributes.addFlashAttribute("message", "User deleted successfully!");
            attributes.addFlashAttribute("type", "success");
        } catch (Exception e) {
            attributes.addFlashAttribute("message", "Error deleting user: " + e.getMessage());
            attributes.addFlashAttribute("type", "danger");
        }
        return "redirect:/admin/users";
    }
}
