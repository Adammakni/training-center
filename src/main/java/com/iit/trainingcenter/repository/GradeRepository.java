package com.iit.trainingcenter.repository;

import com.iit.trainingcenter.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    Optional<Grade> findByStudentIdAndCourseId(Long studentId, Long courseId);

    List<Grade> findByStudentId(Long studentId);

    List<Grade> findByCourseId(Long courseId);

    @Query("SELECT AVG(g.value) FROM Grade g WHERE g.student.id = ?1")
    Double getStudentAverageGrade(Long studentId);

    @Query("SELECT AVG(g.value) FROM Grade g WHERE g.course.id = ?1")
    Double getCourseAverageGrade(Long courseId);

    @Query("SELECT g FROM Grade g WHERE g.student.id = ?1 AND g.value >= 10.0")
    List<Grade> getPassedGradesByStudent(Long studentId);

    List<Grade> findByCourseIdAndAssessment(Long courseId, String assessment);

    Optional<Grade> findByStudentIdAndCourseIdAndAssessment(Long studentId, Long courseId, String assessment);
}
