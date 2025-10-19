package com.studentresultanalyzer.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "branch_stats")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchStat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String branchName;

    private Double avgCgpa;
    private Double passRate; // 0-100
    private Double failRate; // 0-100
}
