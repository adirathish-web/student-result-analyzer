package com.studentresultanalyzer.repository;

import com.studentresultanalyzer.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByRollNo(String rollNo);
    List<Student> findByBranchIgnoreCase(String branch);
}
