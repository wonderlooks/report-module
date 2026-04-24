package com.example.reportsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * 专门为报告生成任务配置的线程池，限制最大并发数，防止 OOM
     */
    @Bean(name = "reportTaskExecutor")
    public Executor reportTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数，保持较低以节省资源
        executor.setCorePoolSize(4);
        // 最大线程数，控制在合理范围内防止CPU或内存耗尽
        executor.setMaxPoolSize(10);
        // 队列容量，若请求超过最大线程数，将放入队列排队
        executor.setQueueCapacity(100);
        // 线程前缀
        executor.setThreadNamePrefix("ReportGen-");
        // 拒绝策略：如果队列满了，由调用者所在线程来执行，或者抛出异常。
        // 这里使用 CallerRunsPolicy，让提交任务的线程（例如定时任务线程或请求线程）阻塞执行，从而实现背压（Backpressure）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
