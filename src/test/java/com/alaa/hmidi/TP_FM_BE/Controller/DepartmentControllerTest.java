package com.alaa.hmidi.TP_FM_BE.Controller;

import com.alaa.hmidi.TP_FM_BE.Entity.Department;
import com.alaa.hmidi.TP_FM_BE.Entity.Student;
import com.alaa.hmidi.TP_FM_BE.Service.DepartmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@ExtendWith(MockitoExtension.class)
class DepartmentControllerTest {

    @Mock
    private DepartmentService departmentService;

    @InjectMocks
    private DepartmentController departmentController;

    private MockMvc mockMvc;

    private Department info;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(departmentController).build();

        info = new Department();
        info.setId(1L);
        info.setName("Informatique");
        info.setDescription("Département informatique");
    }

    @Test
    @DisplayName("POST /api/departments crée un département (201)")
    void add() throws Exception {
        when(departmentService.addDepartment(any(Department.class))).thenReturn(info);

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Informatique\",\"description\":\"Département informatique\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Informatique"));
    }

    @Test
    @DisplayName("GET /api/departments liste les départements")
    void getAll() throws Exception {
        Department maths = new Department();
        maths.setId(2L);
        maths.setName("Maths");
        when(departmentService.getAllDepartments()).thenReturn(List.of(info, maths));

        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].name").value("Maths"));
    }

    @Test
    @DisplayName("GET /api/departments/{id} retourne un département")
    void getById() throws Exception {
        when(departmentService.getDepartmentById(1L)).thenReturn(info);

        mockMvc.perform(get("/api/departments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Département informatique"));
    }

    @Test
    @DisplayName("PUT /api/departments/{id} met à jour un département")
    void update() throws Exception {
        Department updated = new Department();
        updated.setId(1L);
        updated.setName("GL");
        when(departmentService.updateDepartment(eq(1L), any(Department.class))).thenReturn(updated);

        mockMvc.perform(put("/api/departments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"GL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("GL"));
    }

    @Test
    @DisplayName("DELETE /api/departments/{id} retourne 204")
    void deleteDepartment() throws Exception {
        mockMvc.perform(delete("/api/departments/1"))
                .andExpect(status().isNoContent());

        verify(departmentService).deleteDepartment(1L);
    }

    @Test
    @DisplayName("PUT /api/departments/{d}/students/{s} affecte un étudiant")
    void assignStudent() throws Exception {
        Student ali = new Student(5L, "Ali", "L1");
        ali.setDepartment(info);
        when(departmentService.assignStudentToDepartment(1L, 5L)).thenReturn(ali);

        mockMvc.perform(put("/api/departments/1/students/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.department.name").value("Informatique"));
    }

    @Test
    @DisplayName("DELETE /api/departments/students/{s} retire l'étudiant de son département")
    void removeStudent() throws Exception {
        when(departmentService.removeStudentFromDepartment(5L)).thenReturn(new Student(5L, "Ali", "L1"));

        mockMvc.perform(delete("/api/departments/students/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/departments/{id}/students liste les étudiants du département")
    void getStudents() throws Exception {
        when(departmentService.getStudentsByDepartment(1L)).thenReturn(List.of(
                new Student(5L, "Ali", "L1"), new Student(6L, "Sara", "L2")));

        mockMvc.perform(get("/api/departments/1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ali"));
    }
}
