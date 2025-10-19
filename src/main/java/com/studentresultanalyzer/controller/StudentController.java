package com.studentresultanalyzer.controller;

import com.studentresultanalyzer.model.Student;
import com.studentresultanalyzer.service.AuditService;
import com.studentresultanalyzer.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
@CrossOrigin
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;
    private final AuditService auditService;

    @GetMapping
    public Page<Student> list(@RequestParam Optional<String> branch,
                              @RequestParam Optional<Integer> minBacklogs,
                              @RequestParam Optional<Integer> maxBacklogs,
                              @RequestParam Optional<String> q,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "20") int size) {
        if (q.isPresent() && !q.get().isBlank()) {
            return studentService.listStudentsWithSearch(q, branch, minBacklogs, maxBacklogs, page, size);
        }
        return studentService.listStudents(branch, minBacklogs, maxBacklogs, page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return studentService.get(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> create(@RequestBody Student student, @RequestParam(defaultValue = "system") String by) {
        Student created = studentService.create(student);
        auditService.record("create-student", by, "Created student " + created.getRollNo());
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Student student, @RequestParam(defaultValue = "system") String by) {
        return studentService.update(id, student)
                .<ResponseEntity<?>>map(updated -> {
                    auditService.record("update-student", by, "Updated student " + updated.getRollNo());
                    return ResponseEntity.ok(updated);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @RequestParam(defaultValue = "system") String by) {
        studentService.delete(id);
        auditService.record("delete-student", by, "Deleted student id=" + id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk-upload")
    public ResponseEntity<?> bulkUpload(@RequestParam("file") MultipartFile file,
                                        @RequestParam(defaultValue = "system") String by) throws IOException {
        Map<String, Object> result = studentService.bulkUploadCsv(file);
        auditService.record("bulk-upload", by, "Bulk uploaded students: " + result);
        return ResponseEntity.ok(result);
    }
}
