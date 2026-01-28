package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Speciality;
import com.iit.trainingcenter.repository.SpecialityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class SpecialityService {

    private final SpecialityRepository specialityRepository;

    public List<Speciality> getAllSpecialities() {
        return specialityRepository.findAll();
    }

    public Speciality getSpecialityById(Long id) {
        return specialityRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Speciality not found"));
    }

    public Speciality getSpecialityByCode(String code) {
        return specialityRepository.findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Speciality not found"));
    }

    public Speciality createSpeciality(Speciality speciality) {
        if (specialityRepository.findByCode(speciality.getCode()).isPresent()) {
            throw new IllegalArgumentException("Speciality with this code already exists");
        }
        return specialityRepository.save(speciality);
    }

    public Speciality updateSpeciality(Long id, Speciality specialityDetails) {
        Speciality speciality = getSpecialityById(id);
        speciality.setName(specialityDetails.getName());
        speciality.setDescription(specialityDetails.getDescription());
        return specialityRepository.save(speciality);
    }

    public void deleteSpeciality(Long id) {
        if (!specialityRepository.existsById(id)) {
            throw new NoSuchElementException("Speciality not found");
        }
        specialityRepository.deleteById(id);
    }
}
