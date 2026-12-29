package com.automation.dashboard.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Binds custom automation properties from {@code application.yml}.
 *
 * <p>Properties are prefixed with {@code automation.framework.*}.
 */
@Configuration
@Getter
public class AppConfig {

    /**
     * Absolute path to the Selenium framework project root.
     * Example: {@code D:/Automation/SeleniumFramework}
     */
    @Value("${automation.framework.path}")
    private String frameworkPath;

    /**
     * Default report output directory relative to the framework path.
     * Example: {@code target/cucumber-reports}
     */
    @Value("${automation.framework.report-path:target/cucumber-reports}")
    private String reportPath;

    /**
     * Number of days after which execution history records are purged.
     */
    @Value("${automation.framework.retention-days:30}")
    private int retentionDays;
}
