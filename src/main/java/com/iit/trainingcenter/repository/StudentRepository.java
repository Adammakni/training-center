package com.iit.trainingcenter.repository;

import com.iit.trainingcenter.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByMatricule(String matricule);

    Optional<Student> findByEmail(String email);

    Optional<Student> findByUserUsername(String username);

    Optional<Student> findByUser_Id(Long userId);

    List<Student> findBySpecialityId(Long specialityId);

    List<Student> findByStudentGroupId(Long groupId);

    @Query("SELECT s FROM Student s WHERE s.firstName LIKE %?1% OR s.lastName LIKE %?1% OR s.matricule LIKE %?1%")
    List<Student> searchStudents(String keyword);

    List<Student> findByStudentGroupIsNull();
}
