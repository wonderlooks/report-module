package com.example.reportsystem.job;

import com.example.reportsystem.entity.ReportSubscription;
import com.example.reportsystem.repository.ReportSubscriptionRepository;
import com.example.reportsystem.service.ReportGeneratorService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportJobHandler {

    private final ReportSubscriptionRepository subscriptionRepository;
    private final ReportGeneratorService generatorService;

    /**
     * 自动定时生成报告任务。
     * 可以根据配置的 param 参数决定：
     * 1. 传入具体的 subscriptionId，仅为该订阅生成
     * 2. 不传参数，为所有活跃的订阅生成
     */
    @XxlJob("reportGenerateJob")
    public void reportGenerateJob() throws Exception {
        String param = XxlJobHelper.getJobParam();
        log.info("Starting reportGenerateJob with param: {}", param);
        XxlJobHelper.log("Starting reportGenerateJob with param: " + param);

        List<ReportSubscription> subscriptions;
        if (param != null && !param.trim().isEmpty()) {
            try {
                Long subId = Long.parseLong(param.trim());
                subscriptions = subscriptionRepository.findById(subId)
                        .map(List::of)
                        .orElse(List.of());
            } catch (NumberFormatException e) {
                XxlJobHelper.handleFail("Invalid parameter: " + param);
                return;
            }
        } else {
            subscriptions = subscriptionRepository.findByIsActiveTrue();
        }

        if (subscriptions.isEmpty()) {
            XxlJobHelper.log("No active subscriptions found to process.");
            XxlJobHelper.handleSuccess("Finished with 0 subscriptions.");
            return;
        }

        int successCount = 0;
        int failCount = 0;

        for (ReportSubscription sub : subscriptions) {
            try {
                XxlJobHelper.log("Generating report for subscription ID: " + sub.getId() + ", Format: " + sub.getReportFormat());
                
                // 模拟根据业务需要填充报告模板数据
                Map<String, Object> mockData = new HashMap<>();
                mockData.put("title", "Scheduled Report");
                mockData.put("date", java.time.LocalDate.now().toString());
                mockData.put("content", "This report is generated automatically by XXL-JOB.");
                mockData.put("subscriptionId", sub.getId());

                // Set recipient email from subscription record if present
                if (sub.getEmail() != null && !sub.getEmail().trim().isEmpty()) {
                    mockData.put("recipientEmail", sub.getEmail());
                }

                if ("WORD".equalsIgnoreCase(sub.getReportFormat())) {
                    generatorService.generateWordReport(sub.getTemplateId(), mockData, sub.getId());
                } else if ("PDF".equalsIgnoreCase(sub.getReportFormat())) {
                    generatorService.generatePdfReport(sub.getTemplateId(), mockData, sub.getId());
                } else {
                    XxlJobHelper.log("Unsupported report format: " + sub.getReportFormat());
                }
                
                successCount++;
                XxlJobHelper.log("Success for subscription ID: " + sub.getId());
            } catch (Exception e) {
                failCount++;
                XxlJobHelper.log("Failed to generate report for subscription ID: " + sub.getId());
                XxlJobHelper.log(e);
                log.error("Job execution failed for subscription {}", sub.getId(), e);
            }
        }

        String resultMsg = String.format("Processed %d subscriptions. Success: %d, Failed: %d.", subscriptions.size(), successCount, failCount);
        XxlJobHelper.log(resultMsg);
        
        if (failCount > 0) {
            XxlJobHelper.handleFail(resultMsg);
        } else {
            XxlJobHelper.handleSuccess(resultMsg);
        }
    }
}
