package com.automation.dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * AutomationDashboardAPI - Main application entry point.
 *
 * <p>Provides REST APIs for triggering, monitoring, and managing
 * Selenium + Cucumber automation framework executions.
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class AutomationDashboardApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutomationDashboardApiApplication.class, args);
    }
}
