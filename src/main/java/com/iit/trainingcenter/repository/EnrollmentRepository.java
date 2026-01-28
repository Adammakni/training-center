package com.iit.trainingcenter.repository;

import com.iit.trainingcenter.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findByCourseId(Long courseId);

    @Query("SELECT e FROM Enrollment e WHERE e.status = 'ACTIVE' AND e.course.id = ?1")
    List<Enrollment> findActiveEnrollmentsByCourse(Long courseId);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.status = 'ACTIVE' AND e.course.id = ?1")
    Integer getActiveEnrollmentCount(Long courseId);

    @Query("SELECT e.student FROM Enrollment e WHERE e.course.id = ?1 AND e.status = 'ACTIVE'")
    List<com.iit.trainingcenter.entity.Student> findStudentsByCourseId(Long courseId);

    List<Enrollment> findByCourseIdAndStatus(Long courseId, Enrollment.EnrollmentStatus status);
}
