package com.alaa.hmidi.TP_FM_BE.Service;

import com.alaa.hmidi.TP_FM_BE.DTO.StudentDTO;
import com.alaa.hmidi.TP_FM_BE.Entity.Student;
import com.alaa.hmidi.TP_FM_BE.Exceptions.CsvImportException;
import com.alaa.hmidi.TP_FM_BE.Exceptions.StudentNotFoundException;
import com.alaa.hmidi.TP_FM_BE.Repository.StudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires de StudentService.
 * Le repository est simulé (mock) avec Mockito : aucune base de données n'est utilisée.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    // ===================== GET ALL =====================
    @Nested
    @DisplayName("getAllStudents")
    class GetAllStudents {

        @Test
        @DisplayName("retourne une page de DTO triée par id")
        void returnsPageOfDtos() {
            Pageable expected = PageRequest.of(0, 2, Sort.by("id"));
            Page<Student> page = new PageImpl<>(List.of(
                    new Student(1L, "Ali", "L1"),
                    new Student(2L, "Sara", "L2")), expected, 2);
            when(studentRepository.findAll(expected)).thenReturn(page);

            Page<StudentDTO> result = studentService.getAllStudents(0, 2);

            assertThat(result.getTotalElements()).isEqualTo(2);
            assertThat(result.getContent())
                    .extracting(StudentDTO::getId, StudentDTO::getName, StudentDTO::getLevel)
                    .containsExactly(
                            org.assertj.core.groups.Tuple.tuple(1L, "Ali", "L1"),
                            org.assertj.core.groups.Tuple.tuple(2L, "Sara", "L2"));
            verify(studentRepository).findAll(expected);
        }

        @Test
        @DisplayName("retourne une page vide quand il n'y a aucun étudiant")
        void returnsEmptyPage() {
            when(studentRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());

            Page<StudentDTO> result = studentService.getAllStudents(0, 10);

            assertThat(result.getContent()).isEmpty();
        }
    }

    // ===================== SEARCH =====================
    @Nested
    @DisplayName("searchByName")
    class SearchByName {

        @Test
        @DisplayName("retourne les étudiants trouvés (nom nettoyé avec trim)")
        void returnsMatches() {
            Pageable expected = PageRequest.of(0, 10, Sort.by("id"));
            when(studentRepository.findByNameContainingIgnoreCase("ali", expected))
                    .thenReturn(new PageImpl<>(List.of(new Student(1L, "Ali", "L1")), expected, 1));

            Page<StudentDTO> result = studentService.searchByName("  ali  ", 0, 10);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getName()).isEqualTo("Ali");
        }

        @Test
        @DisplayName("lève IllegalArgumentException si le nom est null")
        void nullName() {
            assertThatThrownBy(() -> studentService.searchByName(null, 0, 10))
                    .isInstanceOf(IllegalArgumentException.class);
            verify(studentRepository, never()).findByNameContainingIgnoreCase(any(), any());
        }

        @Test
        @DisplayName("lève IllegalArgumentException si le nom est vide")
        void blankName() {
            assertThatThrownBy(() -> studentService.searchByName("   ", 0, 10))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("name");
        }

        @Test
        @DisplayName("lève StudentNotFoundException si aucun résultat")
        void noResult() {
            when(studentRepository.findByNameContainingIgnoreCase(eq("zzz"), any(Pageable.class)))
                    .thenReturn(Page.empty());

            assertThatThrownBy(() -> studentService.searchByName("zzz", 0, 10))
                    .isInstanceOf(StudentNotFoundException.class)
                    .hasMessageContaining("zzz");
        }
    }

    // ===================== CREATE =====================
    @Test
    @DisplayName("saveStudent délègue au repository et retourne l'étudiant sauvegardé")
    void saveStudent() {
        Student input = new Student(null, "Ali", "L1");
        Student saved = new Student(1L, "Ali", "L1");
        when(studentRepository.save(input)).thenReturn(saved);

        Student result = studentService.saveStudent(input);

        assertThat(result.getId()).isEqualTo(1L);
        verify(studentRepository).save(input);
    }

    // ===================== UPDATE =====================
    @Nested
    @DisplayName("updateStudent")
    class UpdateStudent {

        @Test
        @DisplayName("met à jour le nom et le niveau d'un étudiant existant")
        void updatesExisting() {
            Student existing = new Student(1L, "Ali", "L1");
            when(studentRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

            Student result = studentService.updateStudent(1L, new Student(null, "Ali Ben", "M1"));

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Ali Ben");
            assertThat(result.getLevel()).isEqualTo("M1");
            verify(studentRepository).save(existing);
        }

        @Test
        @DisplayName("lève StudentNotFoundException si l'id n'existe pas")
        void notFound() {
            when(studentRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> studentService.updateStudent(99L, new Student()))
                    .isInstanceOf(StudentNotFoundException.class)
                    .hasMessageContaining("99");
            verify(studentRepository, never()).save(any());
        }
    }

    // ===================== DELETE =====================
    @Nested
    @DisplayName("deleteStudent")
    class DeleteStudent {

        @Test
        @DisplayName("supprime un étudiant existant")
        void deletesExisting() {
            when(studentRepository.existsById(1L)).thenReturn(true);

            studentService.deleteStudent(1L);

            verify(studentRepository).deleteById(1L);
        }

        @Test
        @DisplayName("lève StudentNotFoundException si l'id n'existe pas")
        void notFound() {
            when(studentRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> studentService.deleteStudent(99L))
                    .isInstanceOf(StudentNotFoundException.class);
            verify(studentRepository, never()).deleteById(anyLong());
        }
    }

    // ===================== IMPORT CSV =====================
    @Nested
    @DisplayName("importCsv")
    class ImportCsv {

        private MockMultipartFile csv(String content) {
            return new MockMultipartFile("file", "students.csv", "text/csv",
                    content.getBytes(StandardCharsets.UTF_8));
        }

        @SuppressWarnings("unchecked")
        private List<Student> captureSaved() {
            ArgumentCaptor<List<Student>> captor = ArgumentCaptor.forClass(List.class);
            verify(studentRepository).saveAll(captor.capture());
            return captor.getValue();
        }

        @Test
        @DisplayName("importe un CSV valide séparé par des virgules")
        void commaSeparated() {
            int count = studentService.importCsv(csv("name,level\nAli,L1\nSara,L2\n"));

            assertThat(count).isEqualTo(2);
            assertThat(captureSaved())
                    .extracting(Student::getName, Student::getLevel)
                    .containsExactly(
                            org.assertj.core.groups.Tuple.tuple("Ali", "L1"),
                            org.assertj.core.groups.Tuple.tuple("Sara", "L2"));
        }

        @Test
        @DisplayName("importe un CSV séparé par des points-virgules (Excel FR)")
        void semicolonSeparated() {
            int count = studentService.importCsv(csv("name;level\nAli;L1\n"));

            assertThat(count).isEqualTo(1);
            assertThat(captureSaved().get(0).getName()).isEqualTo("Ali");
        }

        @Test
        @DisplayName("ignore le BOM UTF-8, la casse de l'en-tête, les espaces et les lignes vides")
        void bomCaseTrimAndEmptyLines() {
            int count = studentService.importCsv(csv("﻿Name,LEVEL\n  Ali  ,  L1 \n\nSara,L2\n"));

            assertThat(count).isEqualTo(2);
            List<Student> saved = captureSaved();
            assertThat(saved.get(0).getName()).isEqualTo("Ali");
            assertThat(saved.get(0).getLevel()).isEqualTo("L1");
            assertThat(saved).allMatch(s -> s.getId() == null);
        }

        @Test
        @DisplayName("refuse un fichier vide")
        void emptyFile() {
            assertThatThrownBy(() -> studentService.importCsv(csv("")))
                    .isInstanceOf(CsvImportException.class)
                    .hasMessageContaining("vide");
            verify(studentRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("refuse un en-tête invalide")
        void invalidHeader() {
            assertThatThrownBy(() -> studentService.importCsv(csv("nom,niveau\nAli,L1\n")))
                    .isInstanceOf(CsvImportException.class)
                    .hasMessageContaining("En-tête invalide");
            verify(studentRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("refuse un fichier avec seulement l'en-tête")
        void headerOnly() {
            assertThatThrownBy(() -> studentService.importCsv(csv("name,level\n")))
                    .isInstanceOf(CsvImportException.class)
                    .hasMessageContaining("aucune ligne");
            verify(studentRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("annule tout l'import si une ligne a un champ vide")
        void blankField() {
            assertThatThrownBy(() -> studentService.importCsv(csv("name,level\nAli,L1\n,L2\n")))
                    .isInstanceOf(CsvImportException.class)
                    .hasMessageContaining("'name' ou 'level' vide");
            verify(studentRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("annule tout l'import si une ligne a un mauvais nombre de colonnes")
        void wrongColumnCount() {
            assertThatThrownBy(() -> studentService.importCsv(csv("name,level\nAli,L1,extra\n")))
                    .isInstanceOf(CsvImportException.class)
                    .hasMessageContaining("nombre de colonnes");
            verify(studentRepository, never()).saveAll(anyList());
        }

        @Test
        @DisplayName("transforme une IOException en CsvImportException")
        void ioError() throws IOException {
            MultipartFile broken = mock(MultipartFile.class);
            when(broken.getInputStream()).thenReturn(new InputStream() {
                @Override
                public int read() throws IOException {
                    throw new IOException("disk error");
                }
            });

            assertThatThrownBy(() -> studentService.importCsv(broken))
                    .isInstanceOf(CsvImportException.class)
                    .hasMessageContaining("Impossible de lire");
        }
    }
}
