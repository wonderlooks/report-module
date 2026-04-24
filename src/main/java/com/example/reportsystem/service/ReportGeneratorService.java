package com.example.reportsystem.service;

import com.deepoove.poi.config.Configure;
import com.deepoove.poi.XWPFTemplate;
import com.example.reportsystem.entity.ReportHistory;
import com.example.reportsystem.entity.ReportTemplate;
import com.example.reportsystem.repository.ReportHistoryRepository;
import com.example.reportsystem.repository.ReportTemplateRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import fr.opensagres.poi.xwpf.converter.pdf.PdfConverter;
import fr.opensagres.poi.xwpf.converter.pdf.PdfOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportGeneratorService {

    private final ReportTemplateRepository templateRepository;
    private final ReportHistoryRepository historyRepository;
    private final MinioService minioService;
    private final EmailService emailService;

    @Value("${report.output-dir:/workspace/report-system/data/outputs}")
    private String outputDir;

    /**
     * Generate Word report using poi-tl (Async and Optimized)
     */
    @Async("reportTaskExecutor")
    @Transactional
    public void generateWordReportAsync(Long templateId, Map<String, Object> data, Long subscriptionId) {
        ReportTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String outputFileName = UUID.randomUUID() + ".docx";
        String outputPath = outputDir + File.separator + outputFileName;

        ReportHistory history = new ReportHistory();
        history.setTemplateId(templateId);
        history.setSubscriptionId(subscriptionId);
        history.setReportFormat("WORD");
        history.setFilePath(outputPath);
        history.setStatus("GENERATING");
        history = historyRepository.save(history);

        try {
            // Configure poi-tl for large data / lower memory footprint if needed
            Configure config = Configure.builder().build();
            
            XWPFTemplate xwpfTemplate = XWPFTemplate.compile(template.getFilePath(), config).render(data);
            xwpfTemplate.writeToFile(outputPath);
            xwpfTemplate.close();

            // Upload to MinIO
            try (InputStream is = new FileInputStream(outputPath)) {
                String minioObjectName = "word/" + outputFileName;
                minioService.uploadFile(minioObjectName, is, "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
                history.setMinioObjectName(minioObjectName);
            }

            history.setStatus("SUCCESS");
            
            // Send email if recipient is provided
            if (data.containsKey("recipientEmail")) {
                String toEmail = (String) data.get("recipientEmail");
                emailService.sendReportEmailWithAttachment(
                        toEmail,
                        "您的自动生成报告 (Word)",
                        "<p>您好！</p><p>附件是系统自动为您生成的 Word 格式报告，请查收。</p>",
                        outputPath
                );
            }
        } catch (Exception e) {
            log.error("Failed to generate Word report asynchronously", e);
            history.setStatus("FAILED");
            history.setErrorMessage(e.getMessage());
        }

        historyRepository.save(history);
    }

    /**
     * Generate Word report synchronously (Keep existing behavior but track status)
     */
    public ReportHistory generateWordReport(Long templateId, Map<String, Object> data, Long subscriptionId) {
        ReportTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String outputFileName = UUID.randomUUID() + ".docx";
        String outputPath = outputDir + File.separator + outputFileName;

        ReportHistory history = new ReportHistory();
        history.setTemplateId(templateId);
        history.setSubscriptionId(subscriptionId);
        history.setReportFormat("WORD");
        history.setFilePath(outputPath);
        history.setStatus("GENERATING");
        history = historyRepository.save(history);

        try {
            Configure config = Configure.builder().build();
            XWPFTemplate xwpfTemplate = XWPFTemplate.compile(template.getFilePath(), config).render(data);
            xwpfTemplate.writeToFile(outputPath);
            xwpfTemplate.close();

            // Upload to MinIO
            try (InputStream is = new FileInputStream(outputPath)) {
                String minioObjectName = "word/" + outputFileName;
                minioService.uploadFile(minioObjectName, is, "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
                history.setMinioObjectName(minioObjectName);
            }

            history.setStatus("SUCCESS");
            
            // Send email if recipient is provided
            if (data.containsKey("recipientEmail")) {
                String toEmail = (String) data.get("recipientEmail");
                emailService.sendReportEmailWithAttachment(
                        toEmail,
                        "您的自动生成报告 (PDF)",
                        "<p>您好！</p><p>附件是系统自动为您生成的 PDF 格式报告，请查收。</p>",
                        outputPath
                );
            }
        } catch (Exception e) {
            log.error("Failed to generate Word report", e);
            history.setStatus("FAILED");
            history.setErrorMessage(e.getMessage());
        }

        return historyRepository.save(history);
    }

    /**
     * Generate PDF report using OpenPDF
     */
    public ReportHistory generatePdfReport(Long templateId, Map<String, Object> data, Long subscriptionId) {
        ReportTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String outputFileName = UUID.randomUUID() + ".pdf";
        String outputPath = outputDir + File.separator + outputFileName;

        ReportHistory history = new ReportHistory();
        history.setTemplateId(templateId);
        history.setSubscriptionId(subscriptionId);
        history.setReportFormat("PDF");
        history.setFilePath(outputPath);
        history.setStatus("GENERATING");
        history = historyRepository.save(history);

        try (Document document = new Document()) {
            PdfWriter.getInstance(document, new FileOutputStream(outputPath));
            document.open();
            
            document.add(new Paragraph("Report generated from template: " + template.getName()));
            
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                document.add(new Paragraph(entry.getKey() + ": " + entry.getValue().toString()));
            }
            document.close();

            // Upload to MinIO
            try (InputStream is = new FileInputStream(outputPath)) {
                String minioObjectName = "pdf/" + outputFileName;
                minioService.uploadFile(minioObjectName, is, "application/pdf");
                history.setMinioObjectName(minioObjectName);
            }
            
            history.setStatus("SUCCESS");
            
            // Send email if recipient is provided
            if (data.containsKey("recipientEmail")) {
                String toEmail = (String) data.get("recipientEmail");
                emailService.sendReportEmailWithAttachment(
                        toEmail,
                        "您的自动生成报告 (PDF)",
                        "<p>您好！</p><p>附件是系统自动为您生成的 PDF 格式报告，请查收。</p>",
                        outputPath
                );
            }
        } catch (Exception e) {
            log.error("Failed to generate PDF report", e);
            history.setStatus("FAILED");
            history.setErrorMessage(e.getMessage());
        }

        return historyRepository.save(history);
    }

    /**
     * Generate PDF report asynchronously
     */
    @Async("reportTaskExecutor")
    @Transactional
    public void generatePdfReportAsync(Long templateId, Map<String, Object> data, Long subscriptionId) {
        ReportTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String outputFileName = UUID.randomUUID() + ".pdf";
        String outputPath = outputDir + File.separator + outputFileName;

        ReportHistory history = new ReportHistory();
        history.setTemplateId(templateId);
        history.setSubscriptionId(subscriptionId);
        history.setReportFormat("PDF");
        history.setFilePath(outputPath);
        history.setStatus("GENERATING");
        history = historyRepository.save(history);

        try (Document document = new Document()) {
            PdfWriter.getInstance(document, new FileOutputStream(outputPath));
            document.open();
            
            document.add(new Paragraph("Report generated from template: " + template.getName()));
            
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                document.add(new Paragraph(entry.getKey() + ": " + entry.getValue().toString()));
            }
            document.close();

            // Upload to MinIO
            try (InputStream is = new FileInputStream(outputPath)) {
                String minioObjectName = "pdf/" + outputFileName;
                minioService.uploadFile(minioObjectName, is, "application/pdf");
                history.setMinioObjectName(minioObjectName);
            }
            
            history.setStatus("SUCCESS");
        } catch (Exception e) {
            log.error("Failed to generate PDF report asynchronously", e);
            history.setStatus("FAILED");
            history.setErrorMessage(e.getMessage());
        }

        historyRepository.save(history);
    }
    /**
     * Convert generated Word document to PDF using XDocReport
     */
    public void convertWordToPdf(String wordPath, String pdfPath) throws Exception {
        try (InputStream is = new FileInputStream(wordPath);
             OutputStream os = new FileOutputStream(pdfPath)) {
            XWPFDocument document = new XWPFDocument(is);
            PdfOptions options = PdfOptions.create();
            PdfConverter.getInstance().convert(document, os, options);
        }
    }
}
