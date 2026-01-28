package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.Course;
import com.iit.trainingcenter.entity.Student;
import com.iit.trainingcenter.entity.StudentGroup;
import com.iit.trainingcenter.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    public boolean assignStudentToGroup(Student student, Course course) {
        // If student already has a group, we check if it's one of the course groups
        if (student.getStudentGroup() != null) {
            if (course.getStudentGroups().contains(student.getStudentGroup())) {
                return true;
            }
        }

        // Try to find a group assigned to this COURSE with capacity > 0
        for (StudentGroup group : course.getStudentGroups()) {
            if (group.getCapacity() != null && group.getStudents().size() < group.getCapacity()) {
                student.setStudentGroup(group);
                studentRepository.save(student);
                return true; // Assigned!
            }
        }

        return false; // No space in any group for this course
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found with id: " + id));
    }

    public Student getStudentByMatricule(String matricule) {
        return studentRepository.findByMatricule(matricule)
                .orElseThrow(() -> new NoSuchElementException("Student not found with matricule: " + matricule));
    }

    public Student getStudentByUsername(String username) {
        return studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Student not found for username: " + username));
    }

    public Student createStudent(Student student) {
        if (studentRepository.findByMatricule(student.getMatricule()).isPresent()) {
            throw new IllegalArgumentException("Student with this matricule already exists");
        }
        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Student with this email already exists");
        }
        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, Student studentDetails) {
        Student student = getStudentById(id);
        student.setFirstName(studentDetails.getFirstName());
        student.setLastName(studentDetails.getLastName());
        student.setEmail(studentDetails.getEmail());
        student.setSpeciality(studentDetails.getSpeciality());
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new NoSuchElementException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    public List<Student> searchStudents(String keyword) {
        return studentRepository.searchStudents(keyword);
    }

    public List<Student> getStudentsBySpeciality(Long specialityId) {
        return studentRepository.findBySpecialityId(specialityId);
    }

    public List<Student> getStudentsByGroup(Long groupId) {
        return studentRepository.findByStudentGroupId(groupId);
    }
}
