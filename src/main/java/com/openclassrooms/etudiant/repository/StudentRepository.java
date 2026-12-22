package com.openclassrooms.etudiant.repository;

import com.openclassrooms.etudiant.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmail(String email);

    // utilisé à la modification : le mail ne doit appartenir à aucun autre étudiant
    boolean existsByEmailAndIdNot(String email, Long id);
}
