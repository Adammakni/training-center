package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.User;
import com.iit.trainingcenter.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final com.iit.trainingcenter.repository.StudentRepository studentRepository;
    private final com.iit.trainingcenter.repository.TrainerRepository trainerRepository;
    private final PasswordEncoder passwordEncoder;

    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    public User updateUser(Long id, User userDetails) {
        User user = getUserById(id);
        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());
        return userRepository.save(user);
    }

    public void changePassword(Long id, String oldPassword, String newPassword) {
        User user = getUserById(id);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public java.util.List<User> getAdmins() {
        return userRepository.findByRolesContains(com.iit.trainingcenter.entity.Role.ADMIN);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("User not found");
        }

        // 1. Check and delete linked Student
        studentRepository.findByUser_Id(id).ifPresent(student -> {
            // Note: Student deletion logic might involve more (like deleting grades,
            // enrollments)
            // But we already have cascade = CascadeType.ALL on student.enrollments and
            // student.grades
            studentRepository.delete(student);
        });

        // 2. Check and delete linked Trainer
        trainerRepository.findByUser_Id(id).ifPresent(trainer -> {
            // Note: Trainer deletion might fail if they have active courses (FK constraint
            // in courses table)
            // But TrainerService.deleteTrainer should handle that.
            // Here we do a simple delete. If it fails due to courses, the user will see a
            // specific error.
            trainerRepository.delete(trainer);
        });

        // 3. Finally delete the User
        userRepository.deleteById(id);
    }
}
