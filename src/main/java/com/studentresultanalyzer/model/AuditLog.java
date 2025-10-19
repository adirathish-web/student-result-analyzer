package com.studentresultanalyzer.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "audit_log")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String action; // upload/edit/delete

    @Column(nullable = false)
    private String performedBy;

    @Column(nullable = false)
    private Instant timestamp;

    @Column(length = 1000)
    private String description;
}
