package com.alaa.hmidi.TP_FM_BE.Controller;

import com.alaa.hmidi.TP_FM_BE.DTO.StudentDTO;
import com.alaa.hmidi.TP_FM_BE.Entity.Student;
import com.alaa.hmidi.TP_FM_BE.Exceptions.CsvImportException;
import com.alaa.hmidi.TP_FM_BE.Exceptions.GlobalExceptionHandler;
import com.alaa.hmidi.TP_FM_BE.Exceptions.StudentNotFoundException;
import com.alaa.hmidi.TP_FM_BE.Service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService studentService;

    @InjectMocks
    private StudentController studentController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(studentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /students retourne une page d'étudiants (page=0, size=10 par défaut)")
    void getAllStudents() throws Exception {
        when(studentService.getAllStudents(0, 10)).thenReturn(new PageImpl<>(
                List.of(new StudentDTO(1L, "Ali", "L1")), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Ali"))
                .andExpect(jsonPath("$.content[0].level").value("L1"));

        verify(studentService).getAllStudents(0, 10);
    }

    @Test
    @DisplayName("GET /students?page=2&size=5 transmet les paramètres au service")
    void getAllStudentsWithParams() throws Exception {
        when(studentService.getAllStudents(2, 5)).thenReturn(new PageImpl<>(List.of(), PageRequest.of(2, 5), 0));

        mockMvc.perform(get("/students").param("page", "2").param("size", "5"))
                .andExpect(status().isOk());

        verify(studentService).getAllStudents(2, 5);
    }

    @Test
    @DisplayName("GET /students/search retourne les résultats")
    void search() throws Exception {
        when(studentService.searchByName("ali", 0, 10)).thenReturn(new PageImpl<>(
                List.of(new StudentDTO(1L, "Ali", "L1")), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/students/search").param("name", "ali"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Ali"));
    }

    @Test
    @DisplayName("GET /students/search retourne 404 si aucun étudiant trouvé")
    void searchNotFound() throws Exception {
        when(studentService.searchByName(eq("zzz"), any(Integer.class), any(Integer.class)))
                .thenThrow(new StudentNotFoundException("Aucun étudiant trouvé pour : zzz"));

        mockMvc.perform(get("/students/search").param("name", "zzz"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Aucun étudiant trouvé pour : zzz"));
    }

    @Test
    @DisplayName("GET /students/search retourne 400 si le nom est vide")
    void searchBlankName() throws Exception {
        when(studentService.searchByName(eq(" "), any(Integer.class), any(Integer.class)))
                .thenThrow(new IllegalArgumentException("Le paramètre 'name' ne doit pas être vide."));

        mockMvc.perform(get("/students/search").param("name", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /students crée un étudiant")
    void createStudent() throws Exception {
        when(studentService.saveStudent(any(Student.class))).thenReturn(new Student(1L, "Ali", "L1"));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ali\",\"level\":\"L1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ali"));
    }

    @Test
    @DisplayName("PUT /students/{id} met à jour un étudiant")
    void updateStudent() throws Exception {
        when(studentService.updateStudent(eq(1L), any(Student.class)))
                .thenReturn(new Student(1L, "Ali Ben", "M1"));

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ali Ben\",\"level\":\"M1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ali Ben"))
                .andExpect(jsonPath("$.level").value("M1"));
    }

    @Test
    @DisplayName("PUT /students/{id} retourne 404 si l'étudiant n'existe pas")
    void updateStudentNotFound() throws Exception {
        when(studentService.updateStudent(eq(99L), any(Student.class)))
                .thenThrow(new StudentNotFoundException("Étudiant introuvable (id = 99)"));

        mockMvc.perform(put("/students/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"level\":\"L1\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /students/{id} supprime un étudiant")
    void deleteStudent() throws Exception {
        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isOk());

        verify(studentService).deleteStudent(1L);
    }

    @Test
    @DisplayName("DELETE /students/{id} retourne 404 si l'étudiant n'existe pas")
    void deleteStudentNotFound() throws Exception {
        doThrow(new StudentNotFoundException("Étudiant introuvable (id = 99)"))
                .when(studentService).deleteStudent(99L);

        mockMvc.perform(delete("/students/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /students/import importe un fichier CSV valide")
    void importCsv() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "students.csv", "text/csv",
                "name,level\nAli,L1\n".getBytes());
        when(studentService.importCsv(any())).thenReturn(1);

        mockMvc.perform(multipart("/students/import").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Import réussi"))
                .andExpect(jsonPath("$.imported").value(1));
    }

    @Test
    @DisplayName("POST /students/import refuse un fichier vide (400)")
    void importEmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "students.csv", "text/csv", new byte[0]);

        mockMvc.perform(multipart("/students/import").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Le fichier est vide. Veuillez envoyer un fichier CSV non vide."));

        verify(studentService, never()).importCsv(any());
    }

    @Test
    @DisplayName("POST /students/import refuse un fichier qui n'est pas .csv (400)")
    void importWrongExtension() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "students.txt", "text/plain",
                "name,level\nAli,L1\n".getBytes());

        mockMvc.perform(multipart("/students/import").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le fichier doit être au format .csv"));

        verify(studentService, never()).importCsv(any());
    }

    @Test
    @DisplayName("POST /students/import retourne 400 si le service rejette le contenu")
    void importServiceError() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "students.csv", "text/csv",
                "nom,niveau\nAli,L1\n".getBytes());
        when(studentService.importCsv(any()))
                .thenThrow(new CsvImportException("En-tête invalide. La première ligne doit être : name,level"));

        mockMvc.perform(multipart("/students/import").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("POST /students/import sans fichier retourne 400")
    void importMissingFile() throws Exception {
        mockMvc.perform(multipart("/students/import"))
                .andExpect(status().isBadRequest());
    }
}
