package com.alaa.hmidi.TP_FM_BE.Controller;


import com.alaa.hmidi.TP_FM_BE.Entity.Department;
import com.alaa.hmidi.TP_FM_BE.Entity.Student;
import com.alaa.hmidi.TP_FM_BE.Service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@Tag(name = "Departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @Operation(summary = "Add a department")
    @PostMapping
    public ResponseEntity<Department> add(@RequestBody Department department) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(departmentService.addDepartment(department));
    }

    @Operation(summary = "List all departments")
    @GetMapping
    public List<Department> getAll() {
        return departmentService.getAllDepartments();
    }

    @Operation(summary = "Find a department by id")
    @GetMapping("/{id}")
    public Department getById(@PathVariable Long id) {
        return departmentService.getDepartmentById(id);
    }

    @Operation(summary = "Update a department")
    @PutMapping("/{id}")
    public Department update(@PathVariable Long id, @RequestBody Department department) {
        return departmentService.updateDepartment(id, department);
    }

    @Operation(summary = "Delete a department")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Assign a student to a department")
    @PutMapping("/{departmentId}/students/{studentId}")
    public Student assignStudent(@PathVariable Long departmentId,
                                 @PathVariable Long studentId) {
        return departmentService.assignStudentToDepartment(departmentId, studentId);
    }

    @Operation(summary = "Remove a student from their department")
    @DeleteMapping("/students/{studentId}")
    public Student removeStudent(@PathVariable Long studentId) {
        return departmentService.removeStudentFromDepartment(studentId);
    }

    @Operation(summary = "List students of a department")
    @GetMapping("/{departmentId}/students")
    public List<Student> getStudents(@PathVariable Long departmentId) {
        return departmentService.getStudentsByDepartment(departmentId);
    }
}