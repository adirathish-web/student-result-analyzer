package com.studentresultanalyzer.service;

import com.studentresultanalyzer.model.BranchStat;
import com.studentresultanalyzer.model.Mark;
import com.studentresultanalyzer.model.Student;
import com.studentresultanalyzer.repository.BranchStatRepository;
import com.studentresultanalyzer.repository.MarkRepository;
import com.studentresultanalyzer.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final StudentRepository studentRepository;
    private final MarkRepository markRepository;
    private final BranchStatRepository branchStatRepository;

    public Map<String, Object> overall() {
        List<Student> students = studentRepository.findAll();
        long totalStudents = students.size();
        long totalPassed = students.stream().filter(s -> s.getTotalBacklogs() == 0).count();
        double avgCgpa = students.stream().map(Student::getCgpa).filter(Objects::nonNull).mapToDouble(Double::doubleValue).average().orElse(0.0);
        int totalBacklogs = students.stream().map(Student::getTotalBacklogs).filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
        return Map.of(
                "totalStudents", totalStudents,
                "totalPassed", totalPassed,
                "avgCgpa", round2(avgCgpa),
                "totalBacklogs", totalBacklogs
        );
    }

    public List<Map<String, Object>> byBranch() {
        List<Student> students = studentRepository.findAll();
        Map<String, List<Student>> byBranch = students.stream().collect(Collectors.groupingBy(s -> s.getBranch().toUpperCase()));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<String, List<Student>> e : byBranch.entrySet()) {
            String branch = e.getKey();
            List<Student> st = e.getValue();
            double avgCgpa = st.stream().map(Student::getCgpa).filter(Objects::nonNull).mapToDouble(Double::doubleValue).average().orElse(0.0);
            long passed = st.stream().filter(s -> s.getTotalBacklogs() == 0).count();
            long total = st.size();
            double passRate = total == 0 ? 0 : (passed * 100.0 / total);
            double failRate = 100.0 - passRate;
            list.add(Map.of(
                    "branch", branch,
                    "avgCgpa", round2(avgCgpa),
                    "passRate", round2(passRate),
                    "failRate", round2(failRate)
            ));
        }
        return list;
    }

    public List<Map<String, Object>> topByCgpa(int limit) {
        return studentRepository.findAll().stream()
                .sorted(Comparator.comparing(Student::getCgpa, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .map(s -> Map.of(
                        "id", s.getId(),
                        "rollNo", s.getRollNo(),
                        "name", s.getName(),
                        "branch", s.getBranch(),
                        "cgpa", s.getCgpa()
                ))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> trends() {
        // Semester-wise SGPA trends per branch: compute avg SGPA per semester per branch
        List<Mark> marks = markRepository.findAll();
        Map<String, Map<Integer, List<Double>>> branchSemesterSgpa = new HashMap<>();
        for (Mark m : marks) {
            String branch = Optional.ofNullable(m.getStudent()).map(Student::getBranch).orElse("UNKNOWN").toUpperCase();
            Integer semester = Optional.ofNullable(m.getSemester()).orElse(0);
            Double sgpa = m.getSgpa();
            if (sgpa == null) continue;
            branchSemesterSgpa
                    .computeIfAbsent(branch, b -> new HashMap<>())
                    .computeIfAbsent(semester, s -> new ArrayList<>())
                    .add(sgpa);
        }
        List<Map<String, Object>> trendList = new ArrayList<>();
        for (var e : branchSemesterSgpa.entrySet()) {
            String branch = e.getKey();
            Map<Integer, List<Double>> semMap = e.getValue();
            List<Map<String, Object>> points = semMap.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(se -> Map.of(
                            "semester", se.getKey(),
                            "avgSgpa", round2(se.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0))
                    ))
                    .collect(Collectors.toList());
            trendList.add(Map.of(
                    "branch", branch,
                    "points", points
            ));
        }
        return trendList;
    }

    public List<Map<String, Object>> ranklist(String branch, int semester) {
        // Rank by average SGPA across marks of that semester for students in branch
        List<Student> students = studentRepository.findAll().stream()
                .filter(s -> s.getBranch().equalsIgnoreCase(branch))
                .collect(Collectors.toList());
        Map<Long, List<Mark>> byStudent = markRepository.findAll().stream()
                .filter(m -> m.getSemester() != null && m.getSemester() == semester)
                .collect(Collectors.groupingBy(m -> m.getStudent().getId()));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Student s : students) {
            List<Mark> ms = byStudent.getOrDefault(s.getId(), List.of());
            double avgSgpa = ms.stream().map(Mark::getSgpa).filter(Objects::nonNull).mapToDouble(Double::doubleValue).average().orElse(0.0);
            rows.add(Map.of(
                    "studentId", s.getId(),
                    "rollNo", s.getRollNo(),
                    "name", s.getName(),
                    "sgpa", round2(avgSgpa)
            ));
        }
        // sort desc by SGPA
        rows.sort((a, b) -> Double.compare((Double) b.get("sgpa"), (Double) a.get("sgpa")));
        // add rank
        int rank = 1;
        for (Map<String, Object> r : rows) {
            r.put("rank", rank++);
        }
        return rows;
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
