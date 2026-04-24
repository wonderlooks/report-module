package com.example.reportsystem.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * 异步发送带附件的报告邮件
     *
     * @param to       收件人邮箱
     * @param subject  邮件主题
     * @param content  邮件正文
     * @param filePath 附件文件路径
     */
    @Async("reportTaskExecutor")
    public void sendReportEmailWithAttachment(String to, String subject, String content, String filePath) {
        if (to == null || to.trim().isEmpty()) {
            log.warn("Recipient email is empty, skipping email sending.");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);

            if (filePath != null && !filePath.isEmpty()) {
                File file = new File(filePath);
                if (file.exists()) {
                    FileSystemResource fileResource = new FileSystemResource(file);
                    helper.addAttachment(file.getName(), fileResource);
                } else {
                    log.warn("Attachment file not found at path: {}", filePath);
                }
            }

            mailSender.send(message);
            log.info("Report email successfully sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send report email to: {}", to, e);
        }
    }
}
