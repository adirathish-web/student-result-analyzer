package com.studentresultanalyzer.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "marks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private Integer semester;

    @Column(nullable = false)
    private String subjectName;

    private Integer series1; // out of 40
    private Integer series2; // out of 40
    private Integer endSem;  // out of 60

    private Integer total;   // calculated or provided
    private String grade;    // e.g., O/A+/A/B+/B/C/P/F

    private Double sgpa;     // semester GPA for this subject record context (optional)

    private Integer attempts; // number of attempts for this subject
}
