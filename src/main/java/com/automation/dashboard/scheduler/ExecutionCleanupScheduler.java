package com.automation.dashboard.scheduler;

import com.automation.dashboard.config.AppConfig;
import com.automation.dashboard.repository.ExecutionHistoryRepository;
import com.automation.dashboard.repository.ExecutionLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduled tasks for housekeeping of the execution database.
 *
 * <p>Runs nightly at 02:00 AM server time by default (configurable via
 * {@code automation.framework.retention-days} in {@code application.yml}).
 */
@Component
@Slf4j
public class ExecutionCleanupScheduler {

    private final ExecutionHistoryRepository historyRepository;
    private final ExecutionLogRepository logRepository;
    private final AppConfig appConfig;

    public ExecutionCleanupScheduler(ExecutionHistoryRepository historyRepository,
                                      ExecutionLogRepository logRepository,
                                      AppConfig appConfig) {
        this.historyRepository = historyRepository;
        this.logRepository = logRepository;
        this.appConfig = appConfig;
    }

    /**
     * Deletes execution history and associated logs older than the configured
     * retention window. Runs every day at 02:00 AM.
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void purgeOldExecutions() {
        int retentionDays = appConfig.getRetentionDays();
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);

        log.info("Scheduler: Purging executions older than {} days (before {})", retentionDays, cutoff);

        List<com.automation.dashboard.entity.ExecutionHistory> oldRecords =
                historyRepository.findAll().stream()
                        .filter(h -> h.getCreatedAt() != null && h.getCreatedAt().isBefore(cutoff))
                        .toList();

        for (com.automation.dashboard.entity.ExecutionHistory record : oldRecords) {
            logRepository.deleteByExecutionId(record.getExecutionId());
            historyRepository.delete(record);
        }

        log.info("Scheduler: Purged {} old execution record(s)", oldRecords.size());
    }

    /**
     * Every 5 minutes: log how many records are in the history table.
     * Useful for operational visibility.
     */
    @Scheduled(fixedRate = 300_000)
    public void logExecutionCount() {
        long count = historyRepository.count();
        log.debug("Scheduler: Total execution records in DB = {}", count);
    }
}
