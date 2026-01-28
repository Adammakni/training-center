package com.iit.trainingcenter.service;

import com.iit.trainingcenter.entity.AcademicSession;
import com.iit.trainingcenter.repository.AcademicSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
@RequiredArgsConstructor
public class AcademicSessionService {

    private final AcademicSessionRepository sessionRepository;

    public List<AcademicSession> getAllSessions() {
        return sessionRepository.findAll();
    }

    public AcademicSession getSessionById(Long id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Session not found"));
    }

    public AcademicSession getSessionByCode(String code) {
        return sessionRepository.findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Session not found"));
    }

    public AcademicSession createSession(AcademicSession session) {
        if (sessionRepository.findByCode(session.getCode()).isPresent()) {
            throw new IllegalArgumentException("Session with this code already exists");
        }
        return sessionRepository.save(session);
    }

    public AcademicSession updateSession(Long id, AcademicSession sessionDetails) {
        AcademicSession session = getSessionById(id);
        session.setName(sessionDetails.getName());
        session.setStartDate(sessionDetails.getStartDate());
        session.setEndDate(sessionDetails.getEndDate());
        session.setStatus(sessionDetails.getStatus());
        return sessionRepository.save(session);
    }

    public void deleteSession(Long id) {
        if (!sessionRepository.existsById(id)) {
            throw new NoSuchElementException("Session not found");
        }
        sessionRepository.deleteById(id);
    }

    public AcademicSession getCurrentSession() {
        return sessionRepository.findByStatus(AcademicSession.SessionStatus.ONGOING)
                .orElse(null);
    }
}
