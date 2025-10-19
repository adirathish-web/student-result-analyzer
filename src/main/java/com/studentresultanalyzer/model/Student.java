package com.studentresultanalyzer.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "students")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String rollNo;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String branch;

    @Column(nullable = false)
    private Double cgpa = 0.0;

    @Column(nullable = false)
    private Integer totalBacklogs = 0;

    @Column(nullable = false)
    private Integer clearedBacklogs = 0;
}
