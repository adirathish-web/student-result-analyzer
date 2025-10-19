package com.studentresultanalyzer.repository;

import com.studentresultanalyzer.model.BranchStat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BranchStatRepository extends JpaRepository<BranchStat, Long> {
    Optional<BranchStat> findByBranchNameIgnoreCase(String branchName);
}
