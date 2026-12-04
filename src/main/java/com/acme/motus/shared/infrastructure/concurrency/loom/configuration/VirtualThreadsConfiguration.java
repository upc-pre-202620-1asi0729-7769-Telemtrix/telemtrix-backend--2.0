package com.acme.motus.shared.infrastructure.concurrency.loom.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Virtual-thread backed task executor (Project Loom).
 * Active when {@code spring.threads.virtual.enabled=true}; Tomcat request handling
 * is switched to virtual threads by the same property.
 */
@Configuration
@EnableAsync
@ConditionalOnProperty(name = "spring.threads.virtual.enabled", havingValue = "true")
public class VirtualThreadsConfiguration {

    @Bean(name = {"applicationTaskExecutor", "taskExecutor"})
    public AsyncTaskExecutor applicationTaskExecutor() {
        SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor("motus-vt-");
        executor.setVirtualThreads(true);
        return executor;
    }
}
