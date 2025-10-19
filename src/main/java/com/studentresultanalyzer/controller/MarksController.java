package com.studentresultanalyzer.controller;

import com.studentresultanalyzer.model.Mark;
import com.studentresultanalyzer.service.AuditService;
import com.studentresultanalyzer.service.MarksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/marks")
@CrossOrigin
@RequiredArgsConstructor
public class MarksController {
    private final MarksService marksService;
    private final AuditService auditService;

    @GetMapping("/student/{studentId}")
    public List<Mark> getForStudent(@PathVariable Long studentId) {
        return marksService.getMarksForStudent(studentId);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> payload,
                                    @RequestParam(defaultValue = "system") String by) {
        Long studentId = Long.valueOf(payload.get("studentId").toString());
        Mark mark = new Mark();
        mark.setSemester((Integer) payload.getOrDefault("semester", 0));
        mark.setSubjectName((String) payload.getOrDefault("subjectName", ""));
        mark.setSeries1((Integer) payload.getOrDefault("series1", 0));
        mark.setSeries2((Integer) payload.getOrDefault("series2", 0));
        mark.setEndSem((Integer) payload.getOrDefault("endSem", 0));
        mark.setTotal((Integer) payload.getOrDefault("total", null));
        mark.setGrade((String) payload.getOrDefault("grade", null));
        Object sgpaObj = payload.get("sgpa");
        if (sgpaObj instanceof Number n) mark.setSgpa(n.doubleValue());
        mark.setAttempts((Integer) payload.getOrDefault("attempts", 1));

        Optional<Mark> created = marksService.createMark(mark, studentId);
        return created.<ResponseEntity<?>>map(m -> {
            auditService.record("create-mark", by, "Added mark id=" + m.getId() + " for student=" + studentId);
            return ResponseEntity.ok(m);
        }).orElseGet(() -> ResponseEntity.badRequest().body(Map.of("message", "Invalid studentId")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Mark mark,
                                    @RequestParam(defaultValue = "system") String by) {
        return marksService.updateMark(id, mark)
                .<ResponseEntity<?>>map(m -> {
                    auditService.record("update-mark", by, "Updated mark id=" + id);
                    return ResponseEntity.ok(m);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @RequestParam(defaultValue = "system") String by) {
        marksService.deleteMark(id);
        auditService.record("delete-mark", by, "Deleted mark id=" + id);
        return ResponseEntity.noContent().build();
    }
}
