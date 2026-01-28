package com.iit.trainingcenter.service;

import com.iit.trainingcenter.dto.TrainerRegistrationDTO;
import com.iit.trainingcenter.entity.Role;
import com.iit.trainingcenter.entity.Trainer;
import com.iit.trainingcenter.entity.User;
import com.iit.trainingcenter.repository.TrainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final UserService userService;

    public List<Trainer> getAllTrainers() {
        return trainerRepository.findAll();
    }

    public Trainer getTrainerById(Long id) {
        return trainerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Trainer not found with id: " + id));
    }

    public Trainer getTrainerByUsername(String username) {
        return trainerRepository.findByUserUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Trainer not found for username: " + username));
    }

    public Trainer createTrainer(Trainer trainer) {
        if (trainerRepository.findByEmail(trainer.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Trainer with this email already exists");
        }
        return trainerRepository.save(trainer);
    }

    @Transactional
    public Trainer registerTrainer(TrainerRegistrationDTO registrationDTO) {
        // 1. Create User
        User user = User.builder()
                .username(registrationDTO.getUsername())
                .password(registrationDTO.getPassword()) // UserService will hash it
                .email(registrationDTO.getEmail())
                .firstName(registrationDTO.getFirstName())
                .lastName(registrationDTO.getLastName())
                .roles(java.util.Set.of(Role.TRAINER))
                .enabled(true)
                .build();

        User savedUser = userService.createUser(user);

        // 2. Create Trainer
        Trainer trainer = Trainer.builder()
                .firstName(registrationDTO.getFirstName())
                .lastName(registrationDTO.getLastName())
                .email(registrationDTO.getEmail())
                .speciality(registrationDTO.getSpeciality())
                .user(savedUser)
                .build();

        return createTrainer(trainer);
    }

    public Trainer updateTrainer(Long id, Trainer trainerDetails) {
        Trainer trainer = getTrainerById(id);
        trainer.setFirstName(trainerDetails.getFirstName());
        trainer.setLastName(trainerDetails.getLastName());
        trainer.setEmail(trainerDetails.getEmail());
        trainer.setSpeciality(trainerDetails.getSpeciality());
        return trainerRepository.save(trainer);
    }

    public void deleteTrainer(Long id) {
        if (!trainerRepository.existsById(id)) {
            throw new NoSuchElementException("Trainer not found with id: " + id);
        }
        trainerRepository.deleteById(id);
    }

    public List<Trainer> getTrainersBySpeciality(String speciality) {
        return trainerRepository.findBySpeciality(speciality);
    }

    public List<Trainer> searchTrainers(String keyword) {
        return trainerRepository.searchTrainers(keyword);
    }
}
