package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Grade;
import com.iit.trainingcenter.repository.GradeRepository;
import com.iit.trainingcenter.repository.StudentRepository;
import com.iit.trainingcenter.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public Grade assignGrade(Long studentId, Long courseId, Double value, String assessment) {
        var student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NoSuchElementException("Student not found"));

        var course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NoSuchElementException("Course not found"));

        Grade grade = Grade.builder()
                .student(student)
                .course(course)
                .value(value)
                .assessment(assessment)
                .gradedDate(LocalDate.now())
                .build();

        Grade saved = gradeRepository.save(grade);

        // Notify Student
        emailService.sendGradeNotification(student.getEmail(), student.getFullName(), course.getTitle(), value);
        notificationService.createNotification(student.getUser(),
                "New grade available for " + course.getTitle() + ": " + value + "/20", "GRADE");

        return saved;
    }

    public Grade updateGrade(Long gradeId, Double value) {
        Grade grade = gradeRepository.findById(gradeId)
                .orElseThrow(() -> new NoSuchElementException("Grade not found"));

        grade.setValue(value);
        grade.setGradedDate(LocalDate.now());

        Grade saved = gradeRepository.save(grade);

        // Notify Student
        emailService.sendGradeNotification(grade.getStudent().getEmail(),
                grade.getStudent().getFullName(), grade.getCourse().getTitle(), value);
        notificationService.createNotification(grade.getStudent().getUser(),
                "Your grade for " + grade.getCourse().getTitle() + " has been updated to: " + value + "/20", "GRADE");

        return saved;
    }

    public Double getStudentAverageGrade(Long studentId) {
        return gradeRepository.getStudentAverageGrade(studentId);
    }

    public Double getCourseAverageGrade(Long courseId) {
        return gradeRepository.getCourseAverageGrade(courseId);
    }

    public List<Grade> getStudentGrades(Long studentId) {
        return gradeRepository.findByStudentId(studentId);
    }

    public List<Grade> getCourseGrades(Long courseId) {
        return gradeRepository.findByCourseId(courseId);
    }

    public List<Grade> getStudentPassedGrades(Long studentId) {
        return gradeRepository.getPassedGradesByStudent(studentId);
    }

    public Double calculateSuccessRate(Long courseId) {
        List<Grade> grades = gradeRepository.findByCourseId(courseId);
        if (grades.isEmpty())
            return 0.0;

        long passedCount = grades.stream()
                .filter(Grade::isPassed)
                .count();

        return (passedCount * 100.0) / grades.size();
    }

    public Grade assignGradeWithValidation(Long studentId, Long courseId, Double value, String assessment) {
        // Validate grade range
        if (value < 0.0 || value > 20.0) {
            throw new IllegalArgumentException("Grade must be between 0 and 20");
        }

        return assignGrade(studentId, courseId, value, assessment);
    }

    public Grade updateGradeWithValidation(Long gradeId, Double value) {
        // Validate grade range
        if (value < 0.0 || value > 20.0) {
            throw new IllegalArgumentException("Grade must be between 0 and 20");
        }

        return updateGrade(gradeId, value);
    }

    public List<Grade> getGradesByAssessmentType(Long courseId, String assessment) {
        return gradeRepository.findByCourseIdAndAssessment(courseId, assessment);
    }

    public void deleteGrade(Long gradeId) {
        if (!gradeRepository.existsById(gradeId)) {
            throw new NoSuchElementException("Grade not found with id: " + gradeId);
        }
        gradeRepository.deleteById(gradeId);
    }

    public Grade getGradeById(Long gradeId) {
        return gradeRepository.findById(gradeId)
                .orElseThrow(() -> new NoSuchElementException("Grade not found with id: " + gradeId));
    }
}
