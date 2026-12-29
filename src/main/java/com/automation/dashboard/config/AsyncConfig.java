package com.automation.dashboard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configures a dedicated thread pool for {@code @Async} execution tasks.
 *
 * <p>Each automation run is executed in this pool so REST API responses
 * are never blocked waiting for Maven to finish.
 */
@Configuration
public class AsyncConfig {

    /**
     * Thread pool executor used for {@link org.springframework.scheduling.annotation.Async}
     * methods annotated with {@code @Async("automationExecutor")}.
     */
    @Bean(name = "automationExecutor")
    public Executor automationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Allow up to 5 concurrent automation runs
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(5);

        // Queue up to 10 pending runs before rejecting
        executor.setQueueCapacity(10);

        executor.setThreadNamePrefix("automation-exec-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }
}
