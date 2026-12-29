package com.automation.dashboard.service;

import com.automation.dashboard.dto.ExecutionResponseDTO;
import com.automation.dashboard.dto.ExecutionStatusDTO;
import com.automation.dashboard.entity.ExecutionHistory;
import com.automation.dashboard.exception.ResourceNotFoundException;
import com.automation.dashboard.model.ExecutionStatus;
import com.automation.dashboard.repository.ExecutionHistoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Handles CRUD operations for {@link ExecutionHistory} records and
 * status lifecycle transitions.
 */
@Service
@Slf4j
@Transactional
public class ExecutionHistoryService {

    private final ExecutionHistoryRepository repository;

    public ExecutionHistoryService(ExecutionHistoryRepository repository) {
        this.repository = repository;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Create
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Persists a new execution record in PENDING status.
     */
    public ExecutionHistory create(ExecutionHistory history) {
        log.info("Creating execution record [{}] type={}", history.getExecutionId(), history.getExecutionType());
        return repository.save(history);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Read
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Returns the execution history record by execution ID.
     *
     * @throws ResourceNotFoundException if not found
     */
    @Transactional(readOnly = true)
    public ExecutionHistory findByExecutionId(String executionId) {
        return repository.findByExecutionId(executionId)
                .orElseThrow(() -> new ResourceNotFoundException("Execution", "executionId", executionId));
    }

    /**
     * Returns paginated execution history sorted by start time descending.
     */
    @Transactional(readOnly = true)
    public Page<ExecutionHistory> findAll(Pageable pageable) {
        return repository.findAllByOrderByStartTimeDesc(pageable);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Update
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Marks an execution as RUNNING.
     */
    public void markRunning(String executionId) {
        ExecutionHistory history = findByExecutionId(executionId);
        history.setStatus(ExecutionStatus.RUNNING.name());
        repository.save(history);
        log.info("Execution [{}] marked as RUNNING", executionId);
    }

    /**
     * Marks an execution as STOPPED (manually cancelled).
     */
    public void markStopped(String executionId) {
        ExecutionHistory history = findByExecutionId(executionId);
        history.setStatus(ExecutionStatus.STOPPED.name());
        history.setEndTime(LocalDateTime.now());
        if (history.getStartTime() != null) {
            long duration = java.time.Duration.between(history.getStartTime(), history.getEndTime()).toSeconds();
            history.setExecutionDuration(duration);
        }
        repository.save(history);
        log.info("Execution [{}] marked as STOPPED", executionId);
    }

    /**
     * Finalises an execution with metrics (called when the Maven process exits).
     */
    public void markCompleted(String executionId,
                               ExecutionStatus finalStatus,
                               Integer totalTests,
                               Integer passedTests,
                               Integer failedTests,
                               String reportPath) {

        ExecutionHistory history = findByExecutionId(executionId);
        history.setStatus(finalStatus.name());
        history.setEndTime(LocalDateTime.now());
        history.setTotalTests(totalTests);
        history.setPassedTests(passedTests);
        history.setFailedTests(failedTests);
        history.setReportPath(reportPath);

        if (history.getStartTime() != null) {
            long duration = java.time.Duration.between(history.getStartTime(), history.getEndTime()).toSeconds();
            history.setExecutionDuration(duration);
        }

        repository.save(history);
        log.info("Execution [{}] completed with status={} passed={} failed={}",
                executionId, finalStatus, passedTests, failedTests);
    }

    /**
     * Marks an execution as ERROR when an unexpected exception occurs.
     */
    public void markError(String executionId, String errorMessage) {
        try {
            ExecutionHistory history = findByExecutionId(executionId);
            history.setStatus(ExecutionStatus.ERROR.name());
            history.setEndTime(LocalDateTime.now());
            if (history.getStartTime() != null) {
                long duration = java.time.Duration.between(history.getStartTime(), history.getEndTime()).toSeconds();
                history.setExecutionDuration(duration);
            }
            repository.save(history);
            log.error("Execution [{}] marked as ERROR: {}", executionId, errorMessage);
        } catch (Exception e) {
            log.error("Failed to mark execution [{}] as ERROR: {}", executionId, e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Mapping
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Maps an {@link ExecutionHistory} entity to a status-only DTO.
     */
    public ExecutionStatusDTO toStatusDTO(ExecutionHistory history) {
        return ExecutionStatusDTO.builder()
                .executionId(history.getExecutionId())
                .status(history.getStatus())
                .startTime(history.getStartTime())
                .endTime(history.getEndTime())
                .executionDuration(history.getExecutionDuration())
                .totalTests(history.getTotalTests())
                .passedTests(history.getPassedTests())
                .failedTests(history.getFailedTests())
                .build();
    }

    /**
     * Maps an {@link ExecutionHistory} entity to the full response DTO.
     */
    public ExecutionResponseDTO toResponseDTO(ExecutionHistory history) {
        return ExecutionResponseDTO.builder()
                .id(history.getId())
                .executionId(history.getExecutionId())
                .executionType(history.getExecutionType())
                .executionValue(history.getExecutionValue())
                .status(history.getStatus())
                .startTime(history.getStartTime())
                .endTime(history.getEndTime())
                .totalTests(history.getTotalTests())
                .passedTests(history.getPassedTests())
                .failedTests(history.getFailedTests())
                .executionDuration(history.getExecutionDuration())
                .reportPath(history.getReportPath())
                .browser(history.getBrowser())
                .environment(history.getEnvironment())
                .createdBy(history.getCreatedBy())
                .createdAt(history.getCreatedAt())
                .build();
    }
}
