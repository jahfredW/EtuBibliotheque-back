package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.dto.StudentDTO;
import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.mapper.StudentDtoMapperImpl;
import com.openclassrooms.etudiant.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Test unitaire : le repository est un mock, le mapper est le vrai
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Spy
    private StudentDtoMapperImpl studentDtoMapper;
    @InjectMocks
    private StudentService studentService;

    private StudentDTO dto() {
        StudentDTO dto = new StudentDTO();
        dto.setFirstName("Ada");
        dto.setLastName("Lovelace");
        dto.setEmail("ada@example.com");
        return dto;
    }

    private Student student() {
        return Student.builder().id(1L).firstName("Alan").lastName("Turing").email("alan@example.com").build();
    }

    // un étudiant valide est enregistré
    @Test
    void createStudentSavesIt() {
        when(studentRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        assertThat(studentService.createStudent(dto()).getEmail()).isEqualTo("ada@example.com");
        verify(studentRepository).save(any());
    }

    // deux étudiants ne peuvent pas avoir le même e-mail
    @Test
    void createStudentRefusesDuplicateEmail() {
        when(studentRepository.existsByEmail("ada@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> studentService.createStudent(dto()));
        verify(studentRepository, never()).save(any());
    }

    // un étudiant absent est refusé
    @Test
    void createStudentRefusesNull() {
        assertThrows(IllegalArgumentException.class, () -> studentService.createStudent(null));
    }

    // la liste renvoie des DTO et non des entités
    @Test
    void findAllReturnsDtos() {
        when(studentRepository.findAll()).thenReturn(List.of(student()));

        assertThat(studentService.findAll()).extracting(StudentDTO::getFirstName).containsExactly("Alan");
    }

    // un identifiant inconnu lève une exception (404)
    @Test
    void findByIdThrowsWhenUnknown() {
        when(studentRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> studentService.findById(9L));
    }

    // la modification change les champs sans changer l’identifiant
    @Test
    void updateStudentChangesFieldsAndKeepsId() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student()));
        when(studentRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        StudentDTO result = studentService.updateStudent(1L, dto());

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Ada");
    }

    // on ne peut pas prendre l’e-mail d’un autre étudiant
    @Test
    void updateStudentRefusesEmailOfAnother() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student()));
        when(studentRepository.existsByEmailAndIdNot("ada@example.com", 1L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> studentService.updateStudent(1L, dto()));
        verify(studentRepository, never()).save(any());
    }

    // la suppression porte sur l’étudiant trouvé
    @Test
    void deleteStudentDeletesTheOneFound() {
        Student existing = student();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));

        studentService.deleteStudent(1L);

        verify(studentRepository).delete(existing);
    }
}
