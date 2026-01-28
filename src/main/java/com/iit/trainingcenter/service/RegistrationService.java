package com.iit.trainingcenter.service;

import com.iit.trainingcenter.dto.StudentRegistrationDTO;
import com.iit.trainingcenter.entity.Role;
import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

        private final UserService userService;
        private final StudentService studentService;
        private final SpecialityService specialityService;
        private final EmailService emailService;
        private final NotificationService notificationService;

        @Transactional
        public Student registerStudent(StudentRegistrationDTO registrationDTO) {
                log.info("📝 Atomic registration for user: {}", registrationDTO.getUsername());

                // 1. Create User
                User user = User.builder()
                                .username(registrationDTO.getUsername())
                                .password(registrationDTO.getPassword())
                                .email(registrationDTO.getEmail())
                                .firstName(registrationDTO.getFirstName())
                                .lastName(registrationDTO.getLastName())
                                .roles(Set.of(Role.STUDENT))
                                .enabled(true)
                                .build();

                User savedUser = userService.createUser(user);
                log.debug("✅ User committed: {}", savedUser.getUsername());

                // 2. Create Student
                String generatedMatricule = "STU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

                Student student = Student.builder()
                                .matricule(generatedMatricule)
                                .firstName(registrationDTO.getFirstName())
                                .lastName(registrationDTO.getLastName())
                                .email(registrationDTO.getEmail())
                                .enrollmentDate(LocalDate.now())
                                .speciality(specialityService.getSpecialityById(registrationDTO.getSpecialityId()))
                                .user(savedUser)
                                .build();

                Student savedStudent = studentService.createStudent(student);
                log.debug("✅ Student committed: {}", savedStudent.getMatricule());

                // 3. Send Notification/Email to Student
                emailService.sendRegistrationWelcome(savedUser.getEmail(),
                                savedUser.getFirstName() + " " + savedUser.getLastName());

                log.info("🔔 Triggering system notification for user: {}", savedUser.getUsername());
                notificationService.createNotification(savedUser,
                                "Welcome to the Training Center! Your account has been created.", "SYSTEM");

                // 4. Notify all Admins
                java.util.List<User> admins = userService.getAdmins();
                for (User admin : admins) {
                        notificationService.createNotification(admin,
                                        "New Student Registered: " + savedStudent.getFullName() + " ("
                                                        + savedStudent.getEmail() + ")",
                                        "ADMIN_NOTICE");
                }

                return savedStudent;
        }
}
