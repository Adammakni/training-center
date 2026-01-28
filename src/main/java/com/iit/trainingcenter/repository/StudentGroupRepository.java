package com.iit.trainingcenter.repository;

import com.iit.trainingcenter.entity.StudentGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentGroupRepository extends JpaRepository<StudentGroup, Long> {
    Optional<StudentGroup> findByCode(String code);

    Optional<StudentGroup> findByName(String name);

    java.util.List<StudentGroup> findByCapacityGreaterThan(Integer capacity);
}
