package com.alaa.hmidi.TP_FM_BE.Service;



import com.alaa.hmidi.TP_FM_BE.Entity.Department;
import com.alaa.hmidi.TP_FM_BE.Entity.Student;
import com.alaa.hmidi.TP_FM_BE.Repository.DepartmentRepository;
import com.alaa.hmidi.TP_FM_BE.Repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             StudentRepository studentRepository) {
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
    }

    // Add
    public Department addDepartment(Department department) {
        return departmentRepository.save(department);
    }

    // List
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    // Find by id
    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found with id " + id));
    }

    // Update
    public Department updateDepartment(Long id, Department details) {
        Department department = getDepartmentById(id);
        department.setName(details.getName());
        department.setDescription(details.getDescription());
        return departmentRepository.save(department);
    }

    // Delete (unassign students first to avoid FK constraint errors)
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = getDepartmentById(id);
        for (Student s : department.getStudents()) {
            s.setDepartment(null);
        }
        departmentRepository.delete(department);
    }

    // Assign a student to a department
    @Transactional
    public Student assignStudentToDepartment(Long departmentId, Long studentId) {
        Department department = getDepartmentById(departmentId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id " + studentId));
        student.setDepartment(department);
        return studentRepository.save(student);
    }

    // Remove a student from their department
    @Transactional
    public Student removeStudentFromDepartment(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id " + studentId));
        student.setDepartment(null);
        return studentRepository.save(student);
    }

    // List students of a department
    public List<Student> getStudentsByDepartment(Long departmentId) {
        return getDepartmentById(departmentId).getStudents();
    }
}