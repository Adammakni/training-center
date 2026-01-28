package com.iit.trainingcenter.service;

import com.iit.trainingcenter.dto.StudentRegistrationDTO;
import com.iit.trainingcenter.entity.*;
import com.iit.trainingcenter.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataSeedService {

    private final RegistrationService registrationService;
    private final UserService userService;
    private final TrainerService trainerService;
    private final CourseService courseService;
    private final StudentGroupService studentGroupService;
    private final SpecialityRepository specialityRepository;
    private final AcademicSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final TrainerRepository trainerRepository;
    private final CourseRepository courseRepository;
    private final StudentGroupRepository groupRepository;

    @Transactional
    public void seedData() {
        log.info("Starting database seeding...");

        // Create Specialities
        Speciality informatique = getOrCreateSpeciality("INF", "Informatique",
                "Computer Science and Software Engineering");
        Speciality reseaux = getOrCreateSpeciality("RES", "Réseaux", "Network and Telecommunications");
        Speciality ia = getOrCreateSpeciality("IA", "Intelligence Artificielle",
                "Artificial Intelligence and Data Science");

        // Create Academic Session
        AcademicSession session2025 = sessionRepository.findByCode("2025-2026")
                .orElseGet(() -> sessionRepository.save(AcademicSession.builder()
                        .code("2025-2026")
                        .name("Septembre 2025 - Juin 2026")
                        .startDate(LocalDate.of(2025, 9, 1))
                        .endDate(LocalDate.of(2026, 6, 30))
                        .build()));

        // Create Trainers
        Trainer ahmed = getOrCreateTrainer("Ahmed Mansour", "ahmed.mansour", "ahmed.mansour@iit.tn", "Java Expert");
        Trainer leila = getOrCreateTrainer("Leila Ben Youssef", "leila.by", "leila.by@iit.tn", "Web Development");
        Trainer mohamed = getOrCreateTrainer("Mohamed Salah", "mohamed.salah", "mohamed.salah@iit.tn",
                "Artificial Intelligence");
        Trainer ines = getOrCreateTrainer("Ines Ben Romdhane", "ines.br", "ines.br@iit.tn", "Cloud & DevOps");

        // Create Groups
        StudentGroup g1 = getOrCreateGroup("G1-2025", "Groupe A - 2025", 2);
        StudentGroup g2 = getOrCreateGroup("G2-2025", "Groupe B - 2025", 2);

        // Create Courses
        getOrCreateCourse("JAVA-101", "Java Full Stack", "Comprehensive Java development", 6, ahmed, session2025, g1,
                Set.of(informatique));
        getOrCreateCourse("REACT-201", "React & Modern Frontend", "Modern JavaScript and React", 5, leila, session2025,
                g1, Set.of(informatique));
        getOrCreateCourse("AI-301", "Intelligence Artificielle", "Introduction to Machine Learning", 6, mohamed,
                session2025, g2, Set.of(ia));
        getOrCreateCourse("DO-401", "DevOps & Cloud Computing", "Docker, K8s and CI/CD", 5, ines, session2025, g2,
                Set.of(reseaux, informatique));

        // Register Students
        registerStudent("Jassem", "Aouiti", "jassem", "aouitijassem2@gmail.com", informatique.getId());
        registerStudent("Adem", "Makni", "adem", "ademmakni545@gmail.com", reseaux.getId());
        registerStudent("Yosser", "Laaroussi", "yosser", "yosser.laaroussi@gmail.com", informatique.getId());
        registerStudent("Dorra", "Koubaa", "dorra", "dorrakoubaa01@gmail.com", ia.getId());

        syncExistingCourses(informatique, reseaux, ia);
        log.info("Database seeding completed.");
    }

    private void syncExistingCourses(Speciality informatique, Speciality reseaux, Speciality ia) {
        java.util.List<Course> courses = courseRepository.findAll();
        for (Course course : courses) {
            if (course.getSpecialities() == null || course.getSpecialities().isEmpty()) {
                String title = course.getTitle().toLowerCase();
                if (title.contains("java") || title.contains("informatique") || title.contains("software")) {
                    course.getSpecialities().add(informatique);
                }
                if (title.contains("réseau") || title.contains("network") || title.contains("cloud")
                        || title.contains("devops")) {
                    course.getSpecialities().add(reseaux);
                }
                if (title.contains("intelligence") || title.contains(" ia ") || title.contains("ai")
                        || title.contains("data") || title.contains("machine")) {
                    course.getSpecialities().add(ia);
                }
                // Default to informatique if still empty
                if (course.getSpecialities().isEmpty()) {
                    course.getSpecialities().add(informatique);
                }
                courseRepository.save(course);
            }
        }
    }

    private Speciality getOrCreateSpeciality(String code, String name, String description) {
        return specialityRepository.findByCode(code).orElseGet(() -> {
            Speciality s = Speciality.builder().code(code).name(name).description(description).build();
            return specialityRepository.save(s);
        });
    }

    private Trainer getOrCreateTrainer(String fullName, String username, String email, String speciality) {
        return trainerRepository.findByUserUsername(username).orElseGet(() -> {
            String[] names = fullName.split(" ");
            User user = User.builder()
                    .username(username)
                    .password("password123")
                    .email(email)
                    .firstName(names[0])
                    .lastName(names[names.length - 1])
                    .roles(Set.of(Role.TRAINER))
                    .enabled(true)
                    .build();
            User savedUser = userService.createUser(user);

            Trainer trainer = Trainer.builder()
                    .firstName(names[0])
                    .lastName(names[names.length - 1])
                    .email(email)
                    .speciality(speciality)
                    .user(savedUser)
                    .build();
            return trainerService.createTrainer(trainer);
        });
    }

    private StudentGroup getOrCreateGroup(String code, String name, int capacity) {
        return groupRepository.findByCode(code).orElseGet(() -> studentGroupService.createGroup(StudentGroup.builder()
                .code(code)
                .name(name)
                .capacity(capacity)
                .build()));
    }

    private Course getOrCreateCourse(String code, String title, String desc, int credits, Trainer trainer,
            AcademicSession session, StudentGroup group, Set<Speciality> specialities) {
        return courseRepository.findByCode(code).orElseGet(() -> {
            Course course = Course.builder()
                    .code(code)
                    .title(title)
                    .description(desc)
                    .creditHours(credits)
                    .trainer(trainer)
                    .academicSession(session)
                    .studentGroups(new java.util.HashSet<>(Arrays.asList(group)))
                    .specialities(new java.util.HashSet<>(specialities))
                    .build();
            return courseService.createCourse(course);
        });
    }

    private void registerStudent(String first, String last, String user, String email, Long specId) {
        if (userRepository.findByUsername(user).isEmpty()) {
            StudentRegistrationDTO dto = new StudentRegistrationDTO();
            dto.setFirstName(first);
            dto.setLastName(last);
            dto.setUsername(user);
            dto.setEmail(email);
            dto.setPassword("password123");
            dto.setSpecialityId(specId);
            registrationService.registerStudent(dto);
            log.debug("Registered student: {} {}", first, last);
        } else {
            log.debug("Student {} already exists, skipping...", user);
        }
    }
}
