package com.iit.trainingcenter.controller.web;

import com.iit.trainingcenter.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/courses")
@RequiredArgsConstructor
public class CourseWebController {

    private final CourseService courseService;

    @GetMapping
    public String browseCourses(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        return "courses/catalog";
    }
}
