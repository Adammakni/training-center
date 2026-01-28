package com.iit.trainingcenter.config;

import com.iit.trainingcenter.entity.*;
import com.iit.trainingcenter.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

        private final UserRepository userRepository;
        private final StudentRepository studentRepository;
        private final TrainerRepository trainerRepository;
        private final SpecialityRepository specialityRepository;
        private final CourseRepository courseRepository;
        private final EnrollmentRepository enrollmentRepository;
        private final GradeRepository gradeRepository;
        private final PasswordEncoder passwordEncoder;

        @Bean
        public CommandLineRunner initializeData() {
                return args -> {
                        try {
                                if (userRepository.findByUsername("admin").isEmpty()) {
                                        System.out.println("\n🔄 Loading comprehensive test data...\n");

                                        // ========== 1. Create Specialities ==========
                                        Speciality computerScience = specialityRepository.findByCode("CS")
                                                        .orElseGet(() -> specialityRepository.save(Speciality.builder()
                                                                        .code("CS")
                                                                        .name("Computer Science")
                                                                        .description("Programs focused on algorithmic foundations and technical skills.")
                                                                        .build()));

                                        Speciality softwareEng = specialityRepository.findByCode("SE")
                                                        .orElseGet(() -> specialityRepository.save(Speciality.builder()
                                                                        .code("SE")
                                                                        .name("Software Engineering")
                                                                        .description("Programs focused on building robust and scalable software systems.")
                                                                        .build()));

                                        Speciality dataScience = specialityRepository.findByCode("DS")
                                                        .orElseGet(() -> specialityRepository.save(Speciality.builder()
                                                                        .code("DS")
                                                                        .name("Data Science")
                                                                        .description("Programs focused on data analysis and business intelligence.")
                                                                        .build()));

                                        // ========== 2. Create Users (Admin, Trainer, Student) ==========
                                        User adminUser = User.builder()
                                                        .username("admin")
                                                        .password(passwordEncoder.encode("admin123"))
                                                        .email("admin@trainingcenter.com")
                                                        .firstName("Admin")
                                                        .lastName("User")
                                                        .enabled(true)
                                                        .roles(Set.of(Role.ADMIN))
                                                        .build();
                                        userRepository.save(adminUser);

                                        User trainerUser = User.builder()
                                                        .username("trainer")
                                                        .password(passwordEncoder.encode("train123"))
                                                        .email("trainer@trainingcenter.com")
                                                        .firstName("Sarah")
                                                        .lastName("Connor")
                                                        .enabled(true)
                                                        .roles(Set.of(Role.TRAINER))
                                                        .build();
                                        userRepository.save(trainerUser);

                                        User studentUser1 = User.builder()
                                                        .username("student")
                                                        .password(passwordEncoder.encode("stud123"))
                                                        .email("student@trainingcenter.com")
                                                        .firstName("John")
                                                        .lastName("Doe")
                                                        .enabled(true)
                                                        .roles(Set.of(Role.STUDENT))
                                                        .build();
                                        userRepository.save(studentUser1);

                                        User studentUser2 = User.builder()
                                                        .username("alice")
                                                        .password(passwordEncoder.encode("alice123"))
                                                        .email("alice@example.com")
                                                        .firstName("Alice")
                                                        .lastName("Wonderland")
                                                        .enabled(true)
                                                        .roles(Set.of(Role.STUDENT))
                                                        .build();
                                        userRepository.save(studentUser2);

                                        // ========== 3. Create Trainer & Students ==========
                                        Trainer trainer = Trainer.builder()
                                                        .firstName("Sarah")
                                                        .lastName("Connor")
                                                        .email("trainer@trainingcenter.com")
                                                        .speciality("Cyber Security")
                                                        .user(trainerUser)
                                                        .build();
                                        trainerRepository.save(trainer);

                                        Student student1 = Student.builder()
                                                        .matricule("STU001")
                                                        .firstName("John")
                                                        .lastName("Doe")
                                                        .email("student@trainingcenter.com")
                                                        .enrollmentDate(LocalDate.now().minusMonths(6))
                                                        .speciality(softwareEng)
                                                        .user(studentUser1)
                                                        .build();
                                        studentRepository.save(student1);

                                        Student student2 = Student.builder()
                                                        .matricule("STU002")
                                                        .firstName("Alice")
                                                        .lastName("Wonderland")
                                                        .email("alice@example.com")
                                                        .enrollmentDate(LocalDate.now().minusMonths(3))
                                                        .speciality(dataScience)
                                                        .user(studentUser2)
                                                        .build();
                                        studentRepository.save(student2);

                                        // ========== 4. Create Courses ==========
                                        Course javaCourse = courseRepository.save(Course.builder()
                                                        .code("JAVA101")
                                                        .title("Introduction to Java")
                                                        .description("Master the basics of Java programming.")
                                                        .creditHours(4)
                                                        .trainer(trainer)
                                                        .build());

                                        Course reactCourse = courseRepository.save(Course.builder()
                                                        .code("REACT201")
                                                        .title("Advanced React UI")
                                                        .description("Build stunning user interfaces with React and Bootstrap.")
                                                        .creditHours(3)
                                                        .trainer(trainer)
                                                        .build());

                                        Course mysqlCourse = courseRepository.save(Course.builder()
                                                        .code("DB301")
                                                        .title("Relational Databases & SQL")
                                                        .description("Learn MySQL and database design best practices.")
                                                        .creditHours(3)
                                                        .trainer(trainer)
                                                        .build());

                                        Course pyCourse = courseRepository.save(Course.builder()
                                                        .code("PY101")
                                                        .title("Python for Data Science")
                                                        .description("Using Python for data manipulation and visualization.")
                                                        .creditHours(4)
                                                        .trainer(trainer)
                                                        .build());

                                        // ========== 5. Create Enrollments & Grades (For "John Doe") ==========
                                        enrollmentRepository.save(Enrollment.builder()
                                                        .student(student1)
                                                        .course(javaCourse)
                                                        .enrollmentDate(LocalDate.now().minusMonths(5))
                                                        .status(Enrollment.EnrollmentStatus.ACTIVE)
                                                        .build());

                                        gradeRepository.save(Grade.builder()
                                                        .student(student1)
                                                        .course(javaCourse)
                                                        .value(15.5)
                                                        .assessment("Midterm")
                                                        .gradedDate(LocalDate.now().minusMonths(2))
                                                        .build());

                                        gradeRepository.save(Grade.builder()
                                                        .student(student1)
                                                        .course(javaCourse)
                                                        .value(17.0)
                                                        .assessment("Final Exam")
                                                        .gradedDate(LocalDate.now().minusMonths(1))
                                                        .build());

                                        enrollmentRepository.save(Enrollment.builder()
                                                        .student(student1)
                                                        .course(reactCourse)
                                                        .enrollmentDate(LocalDate.now().minusMonths(4))
                                                        .status(Enrollment.EnrollmentStatus.ACTIVE)
                                                        .build());

                                        gradeRepository.save(Grade.builder()
                                                        .student(student1)
                                                        .course(reactCourse)
                                                        .value(18.5)
                                                        .assessment("Project Release")
                                                        .gradedDate(LocalDate.now().minusDays(15))
                                                        .build());

                                        enrollmentRepository.save(Enrollment.builder()
                                                        .student(student1)
                                                        .course(mysqlCourse)
                                                        .enrollmentDate(LocalDate.now().minusDays(10))
                                                        .status(Enrollment.EnrollmentStatus.ACTIVE)
                                                        .build());

                                        // ========== 6. Create Enrollments for "Alice" ==========
                                        enrollmentRepository.save(Enrollment.builder()
                                                        .student(student2)
                                                        .course(pyCourse)
                                                        .enrollmentDate(LocalDate.now().minusMonths(2))
                                                        .status(Enrollment.EnrollmentStatus.ACTIVE)
                                                        .build());

                                        gradeRepository.save(Grade.builder()
                                                        .student(student2)
                                                        .course(pyCourse)
                                                        .value(14.0)
                                                        .assessment("Analysis Report")
                                                        .gradedDate(LocalDate.now().minusDays(5))
                                                        .build());

                                        System.out.println("✅ PROpersistent TEST DATA LOADED SUCCESSFULLY!");
                                        System.out.println("👤 Students: John Doe (STU001), Alice (STU002)");
                                        System.out.println("📚 Courses: Java, React, SQL, Python\n");
                                }
                        } catch (Exception e) {
                                System.out.println("❌ Error loading data: " + e.getMessage());
                                e.printStackTrace();
                        }
                };
        }
}
