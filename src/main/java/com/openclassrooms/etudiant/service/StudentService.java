package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.dto.StudentDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.mapper.StudentDtoMapper;
import com.openclassrooms.etudiant.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

// Le service reçoit et renvoie des DTO : les entités ne sortent pas de la couche service
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;
    private final StudentDtoMapper studentDtoMapper;

    public StudentDTO createStudent(StudentDTO studentDTO) {
        Assert.notNull(studentDTO, "Student must not be null");
        log.info("Create new student");

        if (studentRepository.existsByEmail(studentDTO.getEmail())) {
            throw new IllegalArgumentException("Student with email " + studentDTO.getEmail() + " already exists");
        }
        Student saved = studentRepository.save(studentDtoMapper.toEntity(studentDTO));
        return studentDtoMapper.toDto(saved);
    }

    public List<StudentDTO> findAll() {
        return studentDtoMapper.toDtos(studentRepository.findAll());
    }

    public StudentDTO findById(Long id) {
        return studentDtoMapper.toDto(getStudentOrThrow(id));
    }

    public StudentDTO updateStudent(Long id, StudentDTO changes) {
        Student existing = getStudentOrThrow(id);

        // un autre étudiant ne doit pas déjà porter ce mail
        if (studentRepository.existsByEmailAndIdNot(changes.getEmail(), id)) {
            throw new IllegalArgumentException("Student with email " + changes.getEmail() + " already exists");
        }

        // on garde l'id et les dates de l'étudiant existant, seuls les champs saisis changent
        existing.setFirstName(changes.getFirstName());
        existing.setLastName(changes.getLastName());
        existing.setEmail(changes.getEmail());
        return studentDtoMapper.toDto(studentRepository.save(existing));
    }

    public void deleteStudent(Long id) {
        studentRepository.delete(getStudentOrThrow(id));
    }

    // 404 si l'étudiant n'existe pas
    private Student getStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student with id " + id + " not found"));
    }
}
