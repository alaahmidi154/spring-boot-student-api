package com.alaa.hmidi.TP_FM_BE.Service;

import com.alaa.hmidi.TP_FM_BE.Entity.Department;
import com.alaa.hmidi.TP_FM_BE.Entity.Student;
import com.alaa.hmidi.TP_FM_BE.Repository.DepartmentRepository;
import com.alaa.hmidi.TP_FM_BE.Repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de DepartmentService (repositories simulés avec Mockito).
 */
@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private DepartmentService departmentService;

    private Department info;

    @BeforeEach
    void setUp() {
        info = new Department();
        info.setId(1L);
        info.setName("Informatique");
        info.setDescription("Département informatique");
    }

    @Test
    @DisplayName("addDepartment sauvegarde le département")
    void addDepartment() {
        when(departmentRepository.save(info)).thenReturn(info);

        assertThat(departmentService.addDepartment(info)).isSameAs(info);
        verify(departmentRepository).save(info);
    }

    @Test
    @DisplayName("getAllDepartments retourne tous les départements")
    void getAllDepartments() {
        Department maths = new Department();
        maths.setName("Maths");
        when(departmentRepository.findAll()).thenReturn(List.of(info, maths));

        assertThat(departmentService.getAllDepartments())
                .extracting(Department::getName)
                .containsExactly("Informatique", "Maths");
    }

    @Test
    @DisplayName("getDepartmentById retourne le département s'il existe")
    void getByIdFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(info));

        assertThat(departmentService.getDepartmentById(1L)).isSameAs(info);
    }

    @Test
    @DisplayName("getDepartmentById lève une exception si l'id n'existe pas")
    void getByIdNotFound() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.getDepartmentById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Department not found with id 99");
    }

    @Test
    @DisplayName("updateDepartment modifie le nom et la description")
    void updateDepartment() {
        Department details = new Department();
        details.setName("Génie Logiciel");
        details.setDescription("GL");
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(info));
        when(departmentRepository.save(any(Department.class))).thenAnswer(inv -> inv.getArgument(0));

        Department result = departmentService.updateDepartment(1L, details);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Génie Logiciel");
        assertThat(result.getDescription()).isEqualTo("GL");
    }

    @Test
    @DisplayName("updateDepartment ne sauvegarde rien si le département n'existe pas")
    void updateDepartmentNotFound() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.updateDepartment(99L, new Department()))
                .isInstanceOf(RuntimeException.class);
        verify(departmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteDepartment détache les étudiants puis supprime le département")
    void deleteDepartment() {
        Student s1 = new Student(1L, "Ali", "L1");
        Student s2 = new Student(2L, "Sara", "L2");
        s1.setDepartment(info);
        s2.setDepartment(info);
        info.setStudents(new ArrayList<>(List.of(s1, s2)));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(info));

        departmentService.deleteDepartment(1L);

        assertThat(s1.getDepartment()).isNull();
        assertThat(s2.getDepartment()).isNull();
        verify(departmentRepository).delete(info);
    }

    @Test
    @DisplayName("deleteDepartment lève une exception si le département n'existe pas")
    void deleteDepartmentNotFound() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.deleteDepartment(99L))
                .isInstanceOf(RuntimeException.class);
        verify(departmentRepository, never()).delete(any());
    }

    @Test
    @DisplayName("assignStudentToDepartment affecte l'étudiant au département")
    void assignStudent() {
        Student ali = new Student(5L, "Ali", "L1");
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(info));
        when(studentRepository.findById(5L)).thenReturn(Optional.of(ali));
        when(studentRepository.save(ali)).thenReturn(ali);

        Student result = departmentService.assignStudentToDepartment(1L, 5L);

        assertThat(result.getDepartment()).isSameAs(info);
        verify(studentRepository).save(ali);
    }

    @Test
    @DisplayName("assignStudentToDepartment lève une exception si l'étudiant n'existe pas")
    void assignStudentNotFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(info));
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.assignStudentToDepartment(1L, 99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Student not found with id 99");
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("assignStudentToDepartment lève une exception si le département n'existe pas")
    void assignStudentDepartmentNotFound() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.assignStudentToDepartment(99L, 5L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Department not found");
        verify(studentRepository, never()).findById(any());
    }

    @Test
    @DisplayName("removeStudentFromDepartment retire le département de l'étudiant")
    void removeStudent() {
        Student ali = new Student(5L, "Ali", "L1");
        ali.setDepartment(info);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(ali));
        when(studentRepository.save(ali)).thenReturn(ali);

        Student result = departmentService.removeStudentFromDepartment(5L);

        assertThat(result.getDepartment()).isNull();
    }

    @Test
    @DisplayName("removeStudentFromDepartment lève une exception si l'étudiant n'existe pas")
    void removeStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.removeStudentFromDepartment(99L))
                .isInstanceOf(RuntimeException.class);
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("getStudentsByDepartment retourne les étudiants du département")
    void getStudentsByDepartment() {
        Student ali = new Student(5L, "Ali", "L1");
        info.setStudents(List.of(ali));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(info));

        assertThat(departmentService.getStudentsByDepartment(1L)).containsExactly(ali);
    }
}
