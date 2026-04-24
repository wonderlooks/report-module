package com.example.reportsystem.repository;

import com.example.reportsystem.entity.ReportHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportHistoryRepository extends JpaRepository<ReportHistory, Long> {
    List<ReportHistory> findByTemplateId(Long templateId);
    List<ReportHistory> OrderByGeneratedAtDesc();
}
