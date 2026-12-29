package com.automation.dashboard.service;

import com.automation.dashboard.config.AppConfig;
import com.automation.dashboard.model.ExecutionStatus;
import com.automation.dashboard.util.CommandBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core execution engine that:
 * <ol>
 *   <li>Builds the Maven command via {@link CommandBuilder}.</li>
 *   <li>Launches the Maven process with {@link ProcessBuilder}.</li>
 *   <li>Streams stdout/stderr into the database via {@link ExecutionLogService}.</li>
 *   <li>Updates {@link ExecutionHistoryService} with the final status.</li>
 * </ol>
 *
 * <p>All public execution methods are annotated with {@code @Async} so the
 * REST layer returns immediately while Maven runs in the background thread pool.
 */
@Service
@Slf4j
public class AutomationExecutionService {

    /** Tracks live Process references so they can be stopped on demand. */
    private final Map<String, Process> activeProcesses = new ConcurrentHashMap<>();

    private final CommandBuilder commandBuilder;
    private final ExecutionHistoryService historyService;
    private final ExecutionLogService logService;
    private final AppConfig appConfig;

    public AutomationExecutionService(CommandBuilder commandBuilder,
                                      ExecutionHistoryService historyService,
                                      ExecutionLogService logService,
                                      AppConfig appConfig) {
        this.commandBuilder = commandBuilder;
        this.historyService = historyService;
        this.logService = logService;
        this.appConfig = appConfig;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Public API
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Asynchronously executes the automation framework using the given parameters.
     * This method returns immediately; Maven runs in the background thread pool.
     *
     * @param executionId   unique ID for this run
     * @param executionType ALL | TAG | FEATURE
     * @param executionValue tag or feature path (may be null for ALL)
     * @param browser        browser name (e.g. chrome)
     * @param environment    environment name (e.g. qa)
     */
    @Async("automationExecutor")
    public void executeAsync(String executionId,
                              String executionType,
                              String executionValue,
                              String browser,
                              String environment) {

        log.info("▶ Starting async execution [{}] type={} value={} browser={} env={}",
                executionId, executionType, executionValue, browser, environment);

        historyService.markRunning(executionId);

        try {
            List<String> command = commandBuilder.build(executionType, executionValue, browser, environment);
            log.info("Maven command: {}", String.join(" ", command));

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(new File(appConfig.getFrameworkPath()));
            pb.redirectErrorStream(true);   // merge stderr into stdout

            Process process = pb.start();
            activeProcesses.put(executionId, process);

            // Stream output line-by-line and save to DB
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    logService.appendLog(executionId, line);
                    log.debug("[{}] {}", executionId, line);
                }
            }

            int exitCode = process.waitFor();
            activeProcesses.remove(executionId);

            // Determine final status from exit code
            ExecutionStatus finalStatus = (exitCode == 0)
                    ? ExecutionStatus.PASSED
                    : ExecutionStatus.FAILED;

            String reportPath = appConfig.getFrameworkPath()
                    + File.separator + appConfig.getReportPath();

            historyService.markCompleted(executionId, finalStatus,
                    null, null, null, reportPath);

            log.info("✓ Execution [{}] finished with status={} exitCode={}",
                    executionId, finalStatus, exitCode);

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            activeProcesses.remove(executionId);
            historyService.markStopped(executionId);
            log.warn("Execution [{}] was interrupted", executionId);

        } catch (Exception e) {
            activeProcesses.remove(executionId);
            historyService.markError(executionId, e.getMessage());
            log.error("✗ Execution [{}] failed with exception: {}", executionId, e.getMessage(), e);
        }
    }

    /**
     * Attempts to stop a running Maven process by execution ID.
     *
     * @param executionId the execution to stop
     * @return {@code true} if a running process was found and destroyed
     */
    public boolean stopExecution(String executionId) {
        Process process = activeProcesses.get(executionId);
        if (process != null && process.isAlive()) {
            process.destroyForcibly();
            activeProcesses.remove(executionId);
            historyService.markStopped(executionId);
            log.info("Execution [{}] was forcibly stopped", executionId);
            return true;
        }
        log.warn("No active process found for execution [{}]", executionId);
        return false;
    }

    /**
     * Returns {@code true} if a Maven process for the given execution ID is alive.
     */
    public boolean isRunning(String executionId) {
        Process process = activeProcesses.get(executionId);
        return process != null && process.isAlive();
    }

    /**
     * Scans the framework path for all .feature files.
     * @return List of relative paths to the feature files.
     */
    public List<String> scanForFeatureFiles() {
        File baseDir = new File(appConfig.getFrameworkPath());
        List<String> featureFiles = new java.util.ArrayList<>();
        if (baseDir.exists() && baseDir.isDirectory()) {
            scanDirectory(baseDir, baseDir, featureFiles);
        }
        return featureFiles;
    }

    private void scanDirectory(File currentDir, File baseDir, List<String> featureFiles) {
        File[] files = currentDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    scanDirectory(file, baseDir, featureFiles);
                } else if (file.getName().endsWith(".feature")) {
                    String relativePath = baseDir.toURI().relativize(file.toURI()).getPath();
                    featureFiles.add(relativePath);
                }
            }
        }
    }
}
