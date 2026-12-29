package com.automation.dashboard.service;

import com.automation.dashboard.dto.ExecutionLogDTO;
import com.automation.dashboard.entity.ExecutionLog;
import com.automation.dashboard.repository.ExecutionLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages persistence and retrieval of {@link ExecutionLog} records.
 * Log entries are streamed in from the Maven process in real time.
 */
@Service
@Slf4j
@Transactional
public class ExecutionLogService {

    private final ExecutionLogRepository repository;

    public ExecutionLogService(ExecutionLogRepository repository) {
        this.repository = repository;
    }

    /**
     * Appends a single console log line for the given execution.
     *
     * @param executionId parent execution identifier
     * @param logLine     raw text line from the Maven process
     */
    public void appendLog(String executionId, String logLine) {
        ExecutionLog log = ExecutionLog.builder()
                .executionId(executionId)
                .logLine(logLine)
                .build();
        repository.save(log);
    }

    /**
     * Returns all log lines for an execution in chronological order.
     *
     * @param executionId parent execution identifier
     * @return ordered list of log DTOs
     */
    @Transactional(readOnly = true)
    public List<ExecutionLogDTO> getLogsForExecution(String executionId) {
        log.debug("Fetching logs for execution [{}]", executionId);
        return repository.findByExecutionIdOrderByCreatedAtAsc(executionId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Deletes all log entries for an execution (used during cleanup).
     */
    public void deleteLogsForExecution(String executionId) {
        repository.deleteByExecutionId(executionId);
        log.info("Deleted logs for execution [{}]", executionId);
    }

    private ExecutionLogDTO toDTO(ExecutionLog entity) {
        return ExecutionLogDTO.builder()
                .id(entity.getId())
                .executionId(entity.getExecutionId())
                .logLine(entity.getLogLine())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
