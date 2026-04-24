package com.example.reportsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "report_history")
public class ReportHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_id", nullable = false)
    private Long templateId;

    @Column(name = "subscription_id")
    private Long subscriptionId; // Null if generated manually

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "report_format", nullable = false, length = 20)
    private String reportFormat; // "WORD" or "PDF"

    @Column(name = "status", nullable = false, length = 20)
    private String status; // "PENDING", "GENERATING", "SUCCESS", "FAILED"

    @Column(name = "minio_object_name", length = 255)
    private String minioObjectName; // Path in MinIO bucket

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "generated_at", updatable = false)
    private LocalDateTime generatedAt;
}
