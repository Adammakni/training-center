package com.iit.trainingcenter.repository;

import com.iit.trainingcenter.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer, Long> {
    Optional<Trainer> findByEmail(String email);

    Optional<Trainer> findByUserUsername(String username);

    Optional<Trainer> findByUser_Id(Long userId);

    List<Trainer> findBySpeciality(String speciality);

    @Query("SELECT t FROM Trainer t WHERE t.firstName LIKE %?1% OR t.lastName LIKE %?1%")
    List<Trainer> searchTrainers(String keyword);
}
