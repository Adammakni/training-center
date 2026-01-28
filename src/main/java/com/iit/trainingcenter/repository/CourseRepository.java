package com.iit.trainingcenter.repository;

import com.iit.trainingcenter.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCode(String code);

    List<Course> findByTrainerId(Long trainerId);

    List<Course> findByAcademicSessionId(Long sessionId);

    @Query("SELECT c FROM Course c WHERE c.title LIKE %?1% OR c.description LIKE %?1%")
    List<Course> searchCourses(String keyword);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = ?1 AND e.status = 'ACTIVE'")
    Integer getEnrollmentCount(Long courseId);
}
