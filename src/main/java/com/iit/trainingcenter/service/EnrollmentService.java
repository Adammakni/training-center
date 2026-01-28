package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Enrollment;
import com.iit.trainingcenter.entity.Enrollment.EnrollmentStatus;
import com.iit.trainingcenter.entity.User;
import com.iit.trainingcenter.repository.EnrollmentRepository;
import com.iit.trainingcenter.repository.StudentRepository;
import com.iit.trainingcenter.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class EnrollmentService {

        private final EnrollmentRepository enrollmentRepository;
        private final StudentRepository studentRepository;
        private final CourseRepository courseRepository;
        private final StudentService studentService;
        private final EmailService emailService;
        private final NotificationService notificationService;
        private final UserService userService;

        public Enrollment enrollStudent(Long studentId, Long courseId) {
                log.info("📘 Processing enrollment: Student ID {} -> Course ID {}", studentId, courseId);
                var student = studentRepository.findById(studentId)
                                .orElseThrow(() -> new NoSuchElementException("Student not found"));

                var course = courseRepository.findById(courseId)
                                .orElseThrow(() -> new NoSuchElementException("Course not found"));

                if (enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId).isPresent()) {
                        log.warn("⚠️ Student {} is already enrolled in course {}", studentId, courseId);
                        throw new IllegalArgumentException("Student is already enrolled in this course");
                }

                // Try to assign a group for this course
                boolean hasGroup = studentService.assignStudentToGroup(student, course);

                Enrollment enrollment = Enrollment.builder()
                                .student(student)
                                .course(course)
                                .enrollmentDate(LocalDate.now())
                                .status(hasGroup ? EnrollmentStatus.ACTIVE : EnrollmentStatus.PENDING)
                                .build();

                Enrollment saved = enrollmentRepository.save(enrollment);
                log.debug("✅ Enrollment saved with ID: {} | Status: {}", saved.getId(), saved.getStatus());

                if (hasGroup) {
                        // Regular flow for Active enrollment
                        emailService.sendEnrollmentConfirmation(student.getEmail(), student.getFullName(),
                                        course.getTitle());
                        notificationService.createNotification(student.getUser(),
                                        "You have successfully enrolled in " + course.getTitle(), "ENROLLMENT");
                } else {
                        // Pending flow - Notify Admin
                        log.warn("🚨 Enrollment PENDING due to capacity for Course: {}", course.getTitle());
                        java.util.List<User> admins = userService.getAdmins();
                        for (User admin : admins) {
                                notificationService.createNotification(admin,
                                                "ENROLLMENT PENDING: Course '" + course.getTitle()
                                                                + "' is full. Student " + student.getFullName()
                                                                + " is on the waiting list.",
                                                "CAPACITY_ALERT");
                        }
                }

                // Send Notification to Trainer (if exists)
                if (course.getTrainer() != null) {
                        log.info("📧 Triggering enrollment notification to trainer: {}",
                                        course.getTrainer().getEmail());
                        emailService.sendTrainerEnrollmentNotification(
                                        course.getTrainer().getEmail(),
                                        course.getTrainer().getFullName(),
                                        student.getFullName(),
                                        course.getTitle(),
                                        enrollment.getEnrollmentDate());

                        if (course.getTrainer().getUser() != null) {
                                notificationService.createNotification(course.getTrainer().getUser(),
                                                "New Student: " + student.getFullName() + " enrolled in "
                                                                + course.getTitle(),
                                                "ENROLLMENT");
                        }
                }

                return saved;
        }

        public void withdrawStudent(Long enrollmentId) {
                log.info("📘 Processing withdrawal for Enrollment ID: {}", enrollmentId);
                Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                                .orElseThrow(() -> new NoSuchElementException("Enrollment not found"));

                enrollment.setStatus(EnrollmentStatus.WITHDRAWN);
                enrollment.setWithdrawalDate(LocalDate.now());
                enrollmentRepository.save(enrollment);
                log.debug("✅ Withdrawal saved for Enrollment ID: {}", enrollmentId);

                // Send Notification to Student
                log.info("📧 Triggering withdrawal email to student: {}", enrollment.getStudent().getEmail());
                emailService.sendUnenrollmentNotification(enrollment.getStudent().getEmail(),
                                enrollment.getStudent().getFullName(),
                                enrollment.getCourse().getTitle());

                notificationService.createNotification(enrollment.getStudent().getUser(),
                                "You have been withdrawn from " + enrollment.getCourse().getTitle(), "WITHDRAWAL");

                // Send Notification to Trainer
                if (enrollment.getCourse().getTrainer() != null) {
                        log.info("📧 Triggering withdrawal notification to trainer: {}",
                                        enrollment.getCourse().getTrainer().getEmail());
                        emailService.sendTrainerWithdrawalNotification(
                                        enrollment.getCourse().getTrainer().getEmail(),
                                        enrollment.getCourse().getTrainer().getFullName(),
                                        enrollment.getStudent().getFullName(),
                                        enrollment.getCourse().getTitle(),
                                        enrollment.getWithdrawalDate());

                        if (enrollment.getCourse().getTrainer().getUser() != null) {
                                notificationService.createNotification(enrollment.getCourse().getTrainer().getUser(),
                                                "Student " + enrollment.getStudent().getFullName() + " withdrew from "
                                                                + enrollment.getCourse().getTitle(),
                                                "WITHDRAWAL");
                        }
                }
        }

        public List<Enrollment> getStudentEnrollments(Long studentId) {
                return enrollmentRepository.findByStudentId(studentId);
        }

        public List<Enrollment> getCourseEnrollments(Long courseId) {
                return enrollmentRepository.findByCourseId(courseId);
        }

        public List<Enrollment> getActiveEnrollmentsByCourse(Long courseId) {
                return enrollmentRepository.findActiveEnrollmentsByCourse(courseId);
        }

        public Integer getActiveEnrollmentCount(Long courseId) {
                return enrollmentRepository.getActiveEnrollmentCount(courseId);
        }
}
