package com.studentresultanalyzer.service;

import com.studentresultanalyzer.model.Mark;
import com.studentresultanalyzer.model.Student;
import com.studentresultanalyzer.repository.MarkRepository;
import com.studentresultanalyzer.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MarksService {
    private final MarkRepository markRepository;
    private final StudentRepository studentRepository;

    public List<Mark> getMarksForStudent(Long studentId) {
        return markRepository.findByStudentId(studentId);
    }

    public Optional<Mark> getById(Long id) {
        return markRepository.findById(id);
    }

    public Optional<Mark> createMark(Mark mark, Long studentId) {
        return studentRepository.findById(studentId).map(student -> {
            mark.setId(null);
            mark.setStudent(student);
            if (mark.getTotal() == null) {
                int s1 = Optional.ofNullable(mark.getSeries1()).orElse(0);
                int s2 = Optional.ofNullable(mark.getSeries2()).orElse(0);
                int end = Optional.ofNullable(mark.getEndSem()).orElse(0);
                mark.setTotal(s1 + s2 + end);
            }
            return markRepository.save(mark);
        });
    }

    public Optional<Mark> updateMark(Long id, Mark updated) {
        return markRepository.findById(id).map(existing -> {
            existing.setSemester(updated.getSemester());
            existing.setSubjectName(updated.getSubjectName());
            existing.setSeries1(updated.getSeries1());
            existing.setSeries2(updated.getSeries2());
            existing.setEndSem(updated.getEndSem());
            existing.setTotal(updated.getTotal());
            existing.setGrade(updated.getGrade());
            existing.setSgpa(updated.getSgpa());
            existing.setAttempts(updated.getAttempts());
            return markRepository.save(existing);
        });
    }

    public void deleteMark(Long id) {
        markRepository.deleteById(id);
    }
}
