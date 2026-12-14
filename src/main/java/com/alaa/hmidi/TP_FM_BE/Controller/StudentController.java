package com.alaa.hmidi.TP_FM_BE.Controller;

import com.alaa.hmidi.TP_FM_BE.DTO.StudentDTO;
import com.alaa.hmidi.TP_FM_BE.Entity.Student;
import com.alaa.hmidi.TP_FM_BE.Exceptions.CsvImportException;
import com.alaa.hmidi.TP_FM_BE.Service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService studentService;

    // GET: http://localhost:8081/students?page=0&size=10
    @GetMapping
    public Page<StudentDTO> getAllStudents(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return studentService.getAllStudents(page, size);
    }

    // GET: http://localhost:8081/students/search?name=ali&page=0&size=10
    @GetMapping("/search")
    public Page<StudentDTO> search(@RequestParam String name,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        return studentService.searchByName(name, page, size);
    }

    // POST: http://localhost:8081/students/import   (form-data, key = file)
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importCsv(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new CsvImportException("Le fichier est vide. Veuillez envoyer un fichier CSV non vide.");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
            throw new CsvImportException("Le fichier doit être au format .csv");
        }
        int count = studentService.importCsv(file);
        return ResponseEntity.ok(Map.of("message", "Import réussi", "imported", count));
    }

    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        return studentService.saveStudent(student);
    }

    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Student student) {
        return studentService.updateStudent(id, student);
    }

    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
    }
}