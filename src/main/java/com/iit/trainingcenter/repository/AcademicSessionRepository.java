package com.iit.trainingcenter.repository;

import com.iit.trainingcenter.entity.AcademicSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AcademicSessionRepository extends JpaRepository<AcademicSession, Long> {
    Optional<AcademicSession> findByCode(String code);

    Optional<AcademicSession> findByStatus(AcademicSession.SessionStatus status);
}
