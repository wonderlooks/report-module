package com.example.reportsystem.repository;

import com.example.reportsystem.entity.ReportSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportSubscriptionRepository extends JpaRepository<ReportSubscription, Long> {
    List<ReportSubscription> findByIsActiveTrue();
    List<ReportSubscription> findByUserId(Long userId);
}
