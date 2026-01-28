package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.repository.CourseRepository;
import com.iit.trainingcenter.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentGroupService groupService;

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Course not found with id: " + id));
    }

    public Course getByCourseCode(String code) {
        return courseRepository.findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Course not found with code: " + code));
    }

    public Course createCourse(Course course) {
        if (courseRepository.findByCode(course.getCode()).isPresent()) {
            throw new IllegalArgumentException("Course with this code already exists");
        }
        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, Course courseDetails) {
        Course course = getCourseById(id);
        course.setTitle(courseDetails.getTitle());
        course.setDescription(courseDetails.getDescription());
        course.setCreditHours(courseDetails.getCreditHours());
        course.setTrainer(courseDetails.getTrainer());
        course.setAcademicSession(courseDetails.getAcademicSession());

        java.util.Set<com.iit.trainingcenter.entity.StudentGroup> newGroups = courseDetails.getStudentGroups();
        course.getStudentGroups().clear();
        if (newGroups != null) {
            course.getStudentGroups().addAll(newGroups);
        }

        course.getSpecialities().clear();
        if (courseDetails.getSpecialities() != null) {
            course.getSpecialities().addAll(courseDetails.getSpecialities());
        }

        Course savedCourse = courseRepository.save(course);

        if (newGroups != null) {
            for (com.iit.trainingcenter.entity.StudentGroup group : newGroups) {
                groupService.pullPendingStudents(group, savedCourse);
            }
        }

        return savedCourse;
    }

    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new NoSuchElementException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    public List<Course> getCoursesByTrainer(Long trainerId) {
        return courseRepository.findByTrainerId(trainerId);
    }

    public List<Course> getCoursesBySession(Long sessionId) {
        return courseRepository.findByAcademicSessionId(sessionId);
    }

    public Integer getEnrollmentCount(Long courseId) {
        return enrollmentRepository.getActiveEnrollmentCount(courseId);
    }

    public List<Course> searchCourses(String keyword) {
        return courseRepository.searchCourses(keyword);
    }

    public List<com.iit.trainingcenter.entity.Student> getEnrolledStudents(Long courseId) {
        return enrollmentRepository.findStudentsByCourseId(courseId);
    }
}
