package com.example.reportsystem.service;

import com.example.reportsystem.entity.ReportTemplate;
import com.example.reportsystem.repository.ReportTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportTemplateService {

    private final ReportTemplateRepository templateRepository;

    public ReportTemplate saveTemplate(ReportTemplate template) {
        return templateRepository.save(template);
    }

    public List<ReportTemplate> getAllTemplates() {
        return templateRepository.findAll();
    }

    public ReportTemplate getTemplateById(Long id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found"));
    }

    public void deleteTemplate(Long id) {
        templateRepository.deleteById(id);
    }
}
