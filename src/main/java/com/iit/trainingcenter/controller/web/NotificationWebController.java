package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.entity.User;
import com.iit.trainingcenter.service.NotificationService;
import com.iit.trainingcenter.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationWebController {

    private final NotificationService notificationService;
    private final UserService userService;

    @GetMapping
    public String showHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getUserByUsername(userDetails.getUsername());
        model.addAttribute("notifications", notificationService.getUserNotifications(user.getId()));
        return "notifications/history";
    }
}
