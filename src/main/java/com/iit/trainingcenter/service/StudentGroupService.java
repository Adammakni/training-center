package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.StudentGroup;
import com.iit.trainingcenter.repository.EnrollmentRepository;
import com.iit.trainingcenter.repository.StudentGroupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentGroupService {

    private final StudentGroupRepository groupRepository;
    private final com.iit.trainingcenter.repository.StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final com.iit.trainingcenter.repository.CourseRepository courseRepository;

    public StudentGroup createGroup(StudentGroup group) {
        if (groupRepository.findByCode(group.getCode()).isPresent()) {
            throw new IllegalArgumentException("Group with this code already exists");
        }

        // We need to save the group first to get an ID if it's new
        StudentGroup savedGroup = groupRepository.save(group);

        // Sync courses (Course is the owning side)
        syncCourses(savedGroup, group.getCourses());

        pullPendingStudents(savedGroup, null);
        return savedGroup;
    }

    public void pullPendingStudents(StudentGroup group, com.iit.trainingcenter.entity.Course extraCourse) {
        if (group.getCapacity() == null || group.getCapacity() <= 0)
            return;

        // 1. Get all courses assigned to this group + explicit extra course
        java.util.Set<com.iit.trainingcenter.entity.Course> courses = new java.util.HashSet<>(group.getCourses());
        if (extraCourse != null) {
            courses.add(extraCourse);
        }

        int currentCount = group.getStudents().size();

        for (com.iit.trainingcenter.entity.Course course : courses) {
            // 2. Find PENDING enrollments for this course
            java.util.List<com.iit.trainingcenter.entity.Enrollment> pendingEnrollments = enrollmentRepository
                    .findByCourseIdAndStatus(course.getId(),
                            com.iit.trainingcenter.entity.Enrollment.EnrollmentStatus.PENDING);

            for (com.iit.trainingcenter.entity.Enrollment enrollment : pendingEnrollments) {
                // Check current group capacity
                if (currentCount < group.getCapacity()) {
                    com.iit.trainingcenter.entity.Student student = enrollment.getStudent();
                    student.setStudentGroup(group);
                    studentRepository.save(student);

                    enrollment.setStatus(com.iit.trainingcenter.entity.Enrollment.EnrollmentStatus.ACTIVE);
                    enrollmentRepository.save(enrollment);
                    currentCount++;
                } else {
                    break; // This group is full
                }
            }
        }
    }

    public List<StudentGroup> getAllGroups() {
        return groupRepository.findAll();
    }

    public StudentGroup getGroupById(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Group not found"));
    }

    public StudentGroup getGroupByCode(String code) {
        return groupRepository.findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Group not found"));
    }

    public StudentGroup updateGroup(Long id, StudentGroup groupDetails) {
        StudentGroup group = getGroupById(id);
        group.setName(groupDetails.getName());
        group.setCapacity(groupDetails.getCapacity());
        group.setCode(groupDetails.getCode());

        StudentGroup saved = groupRepository.save(group);

        // Sync courses
        syncCourses(saved, groupDetails.getCourses());

        pullPendingStudents(saved, null);
        return saved;
    }

    private void syncCourses(StudentGroup group, java.util.Set<com.iit.trainingcenter.entity.Course> selectedCourses) {
        // Force reload from DB to ensure we have the many-to-many links
        group = groupRepository.findById(group.getId()).orElse(group);

        // 1. Get current courses for this group
        java.util.Set<com.iit.trainingcenter.entity.Course> currentCourses = new java.util.HashSet<>(
                group.getCourses());

        // 2. Remove group from courses not in the new selection
        final Long groupIdForLambda = group.getId();
        for (com.iit.trainingcenter.entity.Course course : currentCourses) {
            if (selectedCourses == null || !selectedCourses.stream().anyMatch(c -> c.getId().equals(course.getId()))) {
                course.getStudentGroups().removeIf(g -> g.getId().equals(groupIdForLambda));
                courseRepository.save(course);
            }
        }

        // 3. Add group to new courses
        if (selectedCourses != null) {
            for (com.iit.trainingcenter.entity.Course course : selectedCourses) {
                // Reload course to avoid detached entity issues
                com.iit.trainingcenter.entity.Course managedCourse = courseRepository.findById(course.getId())
                        .orElse(course);
                if (!managedCourse.getStudentGroups().stream().anyMatch(g -> g.getId().equals(groupIdForLambda))) {
                    managedCourse.getStudentGroups().add(group);
                    courseRepository.save(managedCourse);
                }
            }
        }
    }

    public void deleteGroup(Long id) {
        if (!groupRepository.existsById(id)) {
            throw new NoSuchElementException("Group not found");
        }
        groupRepository.deleteById(id);
    }

    public Integer getGroupStudentCount(Long groupId) {
        return getGroupById(groupId).getStudents().size();
    }
}
