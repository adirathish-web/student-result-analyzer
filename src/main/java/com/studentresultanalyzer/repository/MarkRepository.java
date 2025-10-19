package com.studentresultanalyzer.repository;

import com.studentresultanalyzer.model.Mark;
import com.studentresultanalyzer.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MarkRepository extends JpaRepository<Mark, Long> {
    List<Mark> findByStudentId(Long studentId);
    List<Mark> findByStudentAndSemester(Student student, Integer semester);
}
