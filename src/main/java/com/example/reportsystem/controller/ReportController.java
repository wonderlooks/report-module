package com.example.reportsystem.controller;

import com.example.reportsystem.entity.ReportHistory;
import com.example.reportsystem.entity.ReportSubscription;
import com.example.reportsystem.entity.ReportTemplate;
import com.example.reportsystem.repository.ReportHistoryRepository;
import com.example.reportsystem.service.MinioService;
import com.example.reportsystem.service.ReportGeneratorService;
import com.example.reportsystem.service.ReportSubscriptionService;
import com.example.reportsystem.service.ReportTemplateService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportTemplateService templateService;
    private final ReportSubscriptionService subscriptionService;
    private final ReportGeneratorService generatorService;
    private final ReportHistoryRepository historyRepository;
    private final MinioService minioService;

    // --- Template Management ---

    @PostMapping("/templates")
    public ResponseEntity<ReportTemplate> createTemplate(@RequestBody ReportTemplate template) {
        return ResponseEntity.ok(templateService.saveTemplate(template));
    }

    @GetMapping("/templates")
    public ResponseEntity<List<ReportTemplate>> getAllTemplates() {
        return ResponseEntity.ok(templateService.getAllTemplates());
    }

    @DeleteMapping("/templates/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        templateService.deleteTemplate(id);
        return ResponseEntity.ok().build();
    }

    // --- Subscription Management ---

    @PostMapping("/subscriptions")
    public ResponseEntity<ReportSubscription> subscribe(@RequestBody ReportSubscription subscription) {
        return ResponseEntity.ok(subscriptionService.subscribe(subscription));
    }

    @GetMapping("/subscriptions/user/{userId}")
    public ResponseEntity<List<ReportSubscription>> getUserSubscriptions(@PathVariable Long userId) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionsByUserId(userId));
    }

    @DeleteMapping("/subscriptions/{id}")
    public ResponseEntity<Void> unsubscribe(@PathVariable Long id) {
        subscriptionService.unsubscribe(id);
        return ResponseEntity.ok().build();
    }

    // --- Report Generation ---

    @PostMapping("/generate/word/{templateId}")
    public ResponseEntity<String> generateWord(
            @PathVariable Long templateId,
            @RequestBody Map<String, Object> data,
            @RequestParam(defaultValue = "false") boolean async) {
        if (async) {
            generatorService.generateWordReportAsync(templateId, data, null);
            return ResponseEntity.ok("Task submitted");
        } else {
            return ResponseEntity.ok(generatorService.generateWordReport(templateId, data, null).getId().toString());
        }
    }

    @PostMapping("/generate/pdf/{templateId}")
    public ResponseEntity<String> generatePdf(
            @PathVariable Long templateId,
            @RequestBody Map<String, Object> data,
            @RequestParam(defaultValue = "false") boolean async) {
        if (async) {
            generatorService.generatePdfReportAsync(templateId, data, null);
            return ResponseEntity.ok("Task submitted");
        } else {
            return ResponseEntity.ok(generatorService.generatePdfReport(templateId, data, null).getId().toString());
        }
    }

    // --- Report History ---

    @GetMapping("/history/template/{templateId}")
    public ResponseEntity<List<ReportHistory>> getHistoryByTemplate(@PathVariable Long templateId) {
        return ResponseEntity.ok(historyRepository.findByTemplateId(templateId));
    }

    @GetMapping("/history/{id}/download")
    public void downloadReport(@PathVariable Long id,
                               @RequestParam(defaultValue = "false") boolean asPdf,
                               HttpServletResponse response) throws Exception {
        ReportHistory history = historyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("History not found"));

        if (!"SUCCESS".equals(history.getStatus())) {
            throw new RuntimeException("Report generation is not complete yet.");
        }

        String downloadFileName;
        String contentType = "application/octet-stream";
        InputStream in;

        // Extract filename from path or MinIO object name
        String rawFileName = new File(history.getFilePath()).getName();

        if (asPdf && "WORD".equalsIgnoreCase(history.getReportFormat())) {
            // Check local file to convert
            File file = new File(history.getFilePath());
            if (!file.exists()) {
                // If local file is deleted, try to fetch from MinIO and write it temporarily
                if (history.getMinioObjectName() != null) {
                    file.getParentFile().mkdirs();
                    try (InputStream minioStream = minioService.downloadFile(history.getMinioObjectName());
                         OutputStream out = new java.io.FileOutputStream(file)) {
                        minioStream.transferTo(out);
                    }
                } else {
                    throw new RuntimeException("Original file not found for conversion.");
                }
            }

            File pdfFile = new File(file.getParent(), rawFileName.replace(".docx", "") + "_converted.pdf");
            if (!pdfFile.exists()) {
                generatorService.convertWordToPdf(file.getAbsolutePath(), pdfFile.getAbsolutePath());
            }
            in = new FileInputStream(pdfFile);
            downloadFileName = pdfFile.getName();
            contentType = "application/pdf";
        } else {
            // Stream directly from MinIO if available, otherwise from local file
            if (history.getMinioObjectName() != null) {
                in = minioService.downloadFile(history.getMinioObjectName());
                downloadFileName = rawFileName;
            } else {
                File file = new File(history.getFilePath());
                if (!file.exists()) {
                    throw new RuntimeException("File not found");
                }
                in = new FileInputStream(file);
                downloadFileName = file.getName();
            }

            if ("PDF".equalsIgnoreCase(history.getReportFormat())) {
                contentType = "application/pdf";
            } else if ("WORD".equalsIgnoreCase(history.getReportFormat())) {
                contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            }
        }

        response.setContentType(contentType);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadFileName + "\"");

        try (OutputStream out = response.getOutputStream()) {
            in.transferTo(out);
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }
}
