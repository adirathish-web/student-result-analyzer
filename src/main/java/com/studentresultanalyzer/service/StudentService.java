package com.studentresultanalyzer.service;

import com.studentresultanalyzer.model.Student;
import com.studentresultanalyzer.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;

    public Page<Student> listStudents(Optional<String> branch,
                                      Optional<Integer> minBacklogs,
                                      Optional<Integer> maxBacklogs,
                                      int page, int size) {
        Specification<Student> spec = Specification.where(null);
        if (branch.isPresent() && !branch.get().isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("branch")), branch.get().toLowerCase()));
        }
        if (minBacklogs.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("totalBacklogs"), minBacklogs.get()));
        }
        if (maxBacklogs.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("totalBacklogs"), maxBacklogs.get()));
        }
        return studentRepository.findAll(spec, PageRequest.of(page, size));
    }

    public Page<Student> listStudentsWithSearch(Optional<String> queryText,
                                                Optional<String> branch,
                                                Optional<Integer> minBacklogs,
                                                Optional<Integer> maxBacklogs,
                                                int page, int size) {
        Specification<Student> spec = Specification.where(null);
        if (branch.isPresent() && !branch.get().isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(cb.lower(root.get("branch")), branch.get().toLowerCase()));
        }
        if (minBacklogs.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("totalBacklogs"), minBacklogs.get()));
        }
        if (maxBacklogs.isPresent()) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("totalBacklogs"), maxBacklogs.get()));
        }
        if (queryText.isPresent() && !queryText.get().isBlank()) {
            String qt = queryText.get().toLowerCase();
            Double cgpaExact = null;
            try { cgpaExact = Double.parseDouble(qt); } catch (NumberFormatException ignored) {}
            final Double cgpaFilter = cgpaExact;
            String like = "%" + qt + "%";
            spec = spec.and((root, q, cb) -> {
                if (cgpaFilter != null) {
                    return cb.or(
                            cb.like(cb.lower(root.get("name")), like),
                            cb.like(cb.lower(root.get("rollNo")), like),
                            cb.equal(root.get("cgpa"), cgpaFilter)
                    );
                }
                return cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("rollNo")), like)
                );
            });
        }
        return studentRepository.findAll(spec, PageRequest.of(page, size));
    }

    public Optional<Student> get(Long id) {
        return studentRepository.findById(id);
    }

    public Student create(Student student) {
        student.setId(null);
        return studentRepository.save(student);
    }

    public Optional<Student> update(Long id, Student updated) {
        return studentRepository.findById(id).map(s -> {
            s.setRollNo(updated.getRollNo());
            s.setName(updated.getName());
            s.setBranch(updated.getBranch());
            s.setCgpa(updated.getCgpa());
            s.setTotalBacklogs(updated.getTotalBacklogs());
            s.setClearedBacklogs(updated.getClearedBacklogs());
            return studentRepository.save(s);
        });
    }

    public void delete(Long id) {
        studentRepository.deleteById(id);
    }

    public Map<String, Object> bulkUploadCsv(MultipartFile file) throws IOException {
        int created = 0;
        int updated = 0;
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                return Map.of("created", 0, "updated", 0, "errors", List.of("Empty file"));
            }
            // Expected header: roll_no,name,branch,cgpa,total_backlogs,cleared_backlogs
            String line;
            int row = 1;
            while ((line = reader.readLine()) != null) {
                row++;
                if (line.isBlank()) continue;
                String[] parts = line.split(",");
                if (parts.length < 6) {
                    errors.add("Row " + row + ": invalid column count");
                    continue;
                }
                try {
                    String rollNo = parts[0].trim();
                    String name = parts[1].trim();
                    String branch = parts[2].trim();
                    double cgpa = Double.parseDouble(parts[3].trim());
                    int totalBacklogs = Integer.parseInt(parts[4].trim());
                    int clearedBacklogs = Integer.parseInt(parts[5].trim());

                    Optional<Student> existing = studentRepository.findByRollNo(rollNo);
                    if (existing.isPresent()) {
                        Student s = existing.get();
                        s.setName(name);
                        s.setBranch(branch);
                        s.setCgpa(cgpa);
                        s.setTotalBacklogs(totalBacklogs);
                        s.setClearedBacklogs(clearedBacklogs);
                        studentRepository.save(s);
                        updated++;
                    } else {
                        Student s = Student.builder()
                                .rollNo(rollNo)
                                .name(name)
                                .branch(branch)
                                .cgpa(cgpa)
                                .totalBacklogs(totalBacklogs)
                                .clearedBacklogs(clearedBacklogs)
                                .build();
                        studentRepository.save(s);
                        created++;
                    }
                } catch (Exception e) {
                    errors.add("Row " + row + ": " + e.getMessage());
                }
            }
        }
        return Map.of("created", created, "updated", updated, "errors", errors);
    }
}
