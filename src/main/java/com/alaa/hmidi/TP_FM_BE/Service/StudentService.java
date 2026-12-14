package com.alaa.hmidi.TP_FM_BE.Service;


import com.alaa.hmidi.TP_FM_BE.DTO.StudentDTO;
import com.alaa.hmidi.TP_FM_BE.Entity.Student;
import com.alaa.hmidi.TP_FM_BE.Exceptions.CsvImportException;
import com.alaa.hmidi.TP_FM_BE.Exceptions.StudentNotFoundException;
import com.alaa.hmidi.TP_FM_BE.Repository.StudentRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    // ---------- Mapping Entity -> DTO ----------
    private StudentDTO toDTO(Student s) {
        return new StudentDTO(s.getId(), s.getName(), s.getLevel());
    }

    // ---------- GET ALL (paginated) ----------
    public Page<StudentDTO> getAllStudents(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        return studentRepository.findAll(pageable).map(this::toDTO);
        // Page.map(...) = the same as stream().map(...) on a List
    }

    // ---------- SEARCH by name (with exception handling) ----------
    public Page<StudentDTO> searchByName(String name, int page, int size) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le paramètre 'name' ne doit pas être vide.");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        Page<Student> result = studentRepository.findByNameContainingIgnoreCase(name.trim(), pageable);

        if (result.getTotalElements() == 0) {
            throw new StudentNotFoundException("Aucun étudiant trouvé pour : " + name);
        }
        return result.map(this::toDTO);
    }

    // ---------- CREATE ----------
    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }

    // ---------- UPDATE ----------
    public Student updateStudent(Long id, Student details) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Étudiant introuvable (id = " + id + ")"));
        student.setName(details.getName());
        student.setLevel(details.getLevel());
        return studentRepository.save(student);
    }

    // ---------- DELETE ----------
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException("Étudiant introuvable (id = " + id + ")");
        }
        studentRepository.deleteById(id);
    }

    // ---------- IMPORT CSV ----------
    @Transactional   // all-or-nothing: if something fails, nothing is saved
    public int importCsv(MultipartFile file) {
        List<Student> students = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            // 1) Skip the BOM that Excel adds at the start of UTF-8 files
            reader.mark(1);
            if (reader.read() != 0xFEFF) reader.reset();

            // 2) Excel (French settings) saves with ';', others with ',' -> detect it
            reader.mark(8192);
            String firstLine = reader.readLine();
            reader.reset();
            if (firstLine == null || firstLine.isBlank()) {
                throw new CsvImportException("Le fichier CSV est vide.");
            }
            char delimiter = firstLine.contains(";") ? ';' : ',';

            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setDelimiter(delimiter)
                    .setHeader()                  // first line = column names
                    .setSkipHeaderRecord(true)
                    .setIgnoreHeaderCase(true)
                    .setIgnoreEmptyLines(true)
                    .setTrim(true)
                    .build();

            try (CSVParser parser = format.parse(reader)) {

                Set<String> headers = parser.getHeaderNames().stream()
                        .map(h -> h == null ? "" : h.trim().toLowerCase())
                        .collect(Collectors.toSet());
                if (!headers.contains("name") || !headers.contains("level")) {
                    throw new CsvImportException(
                            "En-tête invalide. La première ligne doit être : name,level");
                }

                for (CSVRecord record : parser) {
                    if (!record.isConsistent()) {
                        errors.add("ligne " + record.getRecordNumber() + " : nombre de colonnes incorrect");
                        continue;
                    }
                    String name = record.get("name");
                    String level = record.get("level");
                    if (name.isBlank() || level.isBlank()) {
                        errors.add("ligne " + record.getRecordNumber() + " : 'name' ou 'level' vide");
                        continue;
                    }
                    students.add(new Student(null, name, level));
                }
            }
        } catch (IOException | UncheckedIOException e) {
            throw new CsvImportException("Impossible de lire le fichier CSV.");
        }

        if (!errors.isEmpty()) {
            throw new CsvImportException("Import annulé : " + String.join(" ; ", errors));
        }
        if (students.isEmpty()) {
            throw new CsvImportException("Le fichier ne contient aucune ligne de données.");
        }

        studentRepository.saveAll(students);
        return students.size();
    }
}