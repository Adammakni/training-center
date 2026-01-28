package com.iit.trainingcenter.repository;

import com.iit.trainingcenter.entity.CourseSessions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CourseSessionsRepository extends JpaRepository<CourseSessions, Long> {
        List<CourseSessions> findByCourseId(Long courseId);

        @Query("SELECT s FROM CourseSessions s WHERE s.course.trainer.id = :trainerId " +
                        "AND ((s.startTime < :endTime) AND (s.endTime > :startTime)) " +
                        "AND s.id != :excludedId")
        List<CourseSessions> findOverlappingSessionsForTrainer(@Param("trainerId") Long trainerId,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime,
                        @Param("excludedId") Long excludedId);

        @Query("SELECT s FROM CourseSessions s WHERE s.room = :room " +
                        "AND ((s.startTime < :endTime) AND (s.endTime > :startTime)) " +
                        "AND s.id != :excludedId")
        List<CourseSessions> findOverlappingSessionsForRoom(@Param("room") String room,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime,
                        @Param("excludedId") Long excludedId);

        @Query("SELECT s FROM CourseSessions s JOIN s.course.studentGroups g WHERE g.id IN :groupIds " +
                        "AND ((s.startTime < :endTime) AND (s.endTime > :startTime)) " +
                        "AND s.id != :excludedId")
        List<CourseSessions> findOverlappingSessionsForGroups(@Param("groupIds") java.util.Collection<Long> groupIds,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime,
                        @Param("excludedId") Long excludedId);

        @Query("SELECT s FROM CourseSessions s JOIN s.course.studentGroups g WHERE g.id = :groupId AND s.startTime >= :now ORDER BY s.startTime ASC")
        List<CourseSessions> findUpcomingSessionsForGroup(@Param("groupId") Long groupId,
                        @Param("now") LocalDateTime now);

        @Query("SELECT s FROM CourseSessions s JOIN s.course.enrollments e WHERE e.student.id IN :studentIds " +
                        "AND ((s.startTime < :endTime) AND (s.endTime > :startTime)) " +
                        "AND s.id != :excludedId")
        List<CourseSessions> findOverlappingSessionsForStudents(
                        @Param("studentIds") java.util.Collection<Long> studentIds,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime,
                        @Param("excludedId") Long excludedId);

        @Query("SELECT s FROM CourseSessions s WHERE s.course.trainer.id = :trainerId AND s.startTime >= :now ORDER BY s.startTime ASC")
        List<CourseSessions> findUpcomingSessionsForTrainer(@Param("trainerId") Long trainerId,
                        @Param("now") LocalDateTime now);

        @Query("SELECT s FROM CourseSessions s WHERE s.course.trainer.id = :trainerId ORDER BY s.startTime ASC")
        List<CourseSessions> findAllSessionsForTrainer(@Param("trainerId") Long trainerId);

        // Legacy support (optional, can remove if unused, but I'll leave them to
        // minimize breaking change if something else uses them)
        @Query("SELECT s FROM CourseSessions s JOIN s.course c JOIN c.enrollments e WHERE e.student.id = :studentId ORDER BY s.startTime ASC")
        List<CourseSessions> findSessionsByStudentId(@Param("studentId") Long studentId);

        @Query("SELECT cs FROM CourseSessions cs WHERE cs.course.id = ?1 AND cs.status = 'SCHEDULED' ORDER BY cs.startTime ASC")
        List<CourseSessions> getUpcomingSessionsByCourse(Long courseId);
}
