package com.iit.trainingcenter.controller.api;

import com.iit.trainingcenter.entity.Speciality;
import com.iit.trainingcenter.service.SpecialityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/specialites")
@RequiredArgsConstructor
public class SpecialityApiController {

    private final SpecialityService specialityService;

    @GetMapping
    public ResponseEntity<List<Speciality>> getAllSpecialities() {
        return ResponseEntity.ok(specialityService.getAllSpecialities());
    }
}
