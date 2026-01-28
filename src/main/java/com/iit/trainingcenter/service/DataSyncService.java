package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Enrollment;
import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.repository.EnrollmentRepository;
import com.iit.trainingcenter.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataSyncService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentService studentService;

    /**
     * This method runs automatically when the application starts.
     * It ensures existing students who don't have a group are assigned to one
     * based on their course enrollments and capacity.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void syncExistingStudentGroups() {
        log.info("🔄 Starting Post-Update Data Synchronization...");

        List<Student> studentsWithoutGroups = studentRepository.findByStudentGroupIsNull();
        log.info("🔍 Found {} students currently in the Waiting List.", studentsWithoutGroups.size());

        int count = 0;
        for (Student student : studentsWithoutGroups) {
            List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());

            for (Enrollment enrollment : enrollments) {
                if (enrollment.getStatus() == Enrollment.EnrollmentStatus.ACTIVE ||
                        enrollment.getStatus() == Enrollment.EnrollmentStatus.PENDING) {

                    boolean assigned = studentService.assignStudentToGroup(student, enrollment.getCourse());

                    if (assigned) {
                        enrollment.setStatus(Enrollment.EnrollmentStatus.ACTIVE);
                        enrollmentRepository.save(enrollment);
                        count++;
                        log.debug("✅ Retroactively assigned Student {} to a group via Course {}",
                                student.getFullName(), enrollment.getCourse().getTitle());
                        break; // Stop after first successful group assignment
                    } else {
                        // Mark enrollment as PENDING if not already
                        if (enrollment.getStatus() != Enrollment.EnrollmentStatus.PENDING) {
                            enrollment.setStatus(Enrollment.EnrollmentStatus.PENDING);
                            enrollmentRepository.save(enrollment);
                        }
                    }
                }
            }
        }

        log.info("✨ Data Synchronization complete. {} students were moved from Waiting List to Active Groups.", count);
    }
}
