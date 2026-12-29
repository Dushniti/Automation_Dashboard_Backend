package com.automation.dashboard.controller;

import com.automation.dashboard.dto.*;
import com.automation.dashboard.entity.ExecutionHistory;
import com.automation.dashboard.exception.BusinessException;
import com.automation.dashboard.model.ExecutionStatus;
import com.automation.dashboard.service.AutomationExecutionService;
import com.automation.dashboard.service.ExecutionHistoryService;
import com.automation.dashboard.service.ExecutionLogService;
import com.automation.dashboard.util.ExecutionIdGenerator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST controller exposing all automation execution management endpoints
 * under the {@code /api/v1/executions} base path.
 *
 * <p>All endpoints return JSON. Errors are handled by
 * {@link com.automation.dashboard.exception.GlobalExceptionHandler}.
 */
@RestController
@RequestMapping("/api/v1/executions")
@Tag(name = "Execution Management", description = "APIs for triggering and monitoring automation executions")
@Slf4j
public class ExecutionController {

    private final AutomationExecutionService executionService;
    private final ExecutionHistoryService historyService;
    private final ExecutionLogService logService;
    private final ExecutionIdGenerator idGenerator;

    public ExecutionController(AutomationExecutionService executionService,
                                ExecutionHistoryService historyService,
                                ExecutionLogService logService,
                                ExecutionIdGenerator idGenerator) {
        this.executionService = executionService;
        this.historyService = historyService;
        this.logService = logService;
        this.idGenerator = idGenerator;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // POST /api/v1/executions/run
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Triggers a new automation execution asynchronously.
     *
     * <p>Returns 202 Accepted immediately; the Maven process runs in the background.
     *
     * <p>Example request:
     * <pre>
     * POST /api/v1/executions/run
     * {
     *   "executionType": "TAG",
     *   "executionValue": "@smoke",
     *   "browser": "chrome",
     *   "environment": "qa"
     * }
     * </pre>
     */
    @PostMapping("/run")
    @Operation(summary = "Start a new automation execution",
               description = "Triggers Maven asynchronously. Returns 202 immediately with execution ID.")
    public ResponseEntity<ExecutionResponseDTO> startExecution(
            @Valid @RequestBody ExecutionRequestDTO request) {

        log.info("▶ API: Start execution request received type={} value={}",
                request.getExecutionType(), request.getExecutionValue());

        // Validate: TAG/FEATURE require a value
        if (!"ALL".equalsIgnoreCase(request.getExecutionType())
                && (request.getExecutionValue() == null || request.getExecutionValue().isBlank())) {
            throw new BusinessException(
                    "executionValue is required for type " + request.getExecutionType(),
                    org.springframework.http.HttpStatus.BAD_REQUEST);
        }

        // Generate unique execution ID
        String executionId = idGenerator.generate();

        // Persist the initial PENDING record
        ExecutionHistory history = ExecutionHistory.builder()
                .executionId(executionId)
                .executionType(request.getExecutionType().toUpperCase())
                .executionValue(request.getExecutionValue())
                .status(ExecutionStatus.PENDING.name())
                .browser(request.getBrowser())
                .environment(request.getEnvironment())
                .createdBy(request.getCreatedBy() != null ? request.getCreatedBy() : "SYSTEM")
                .startTime(LocalDateTime.now())
                .build();

        historyService.create(history);

        // Fire-and-forget – response returns before Maven finishes
        executionService.executeAsync(
                executionId,
                request.getExecutionType(),
                request.getExecutionValue(),
                request.getBrowser(),
                request.getEnvironment()
        );

        ExecutionResponseDTO response = ExecutionResponseDTO.builder()
                .executionId(executionId)
                .status(ExecutionStatus.PENDING.name())
                .executionType(request.getExecutionType())
                .executionValue(request.getExecutionValue())
                .browser(request.getBrowser())
                .environment(request.getEnvironment())
                .startTime(history.getStartTime())
                .message("Execution started successfully. Track status using executionId.")
                .build();

        log.info("✓ Execution [{}] accepted and queued", executionId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /api/v1/executions/features
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Returns a list of all feature files in the automation framework project.
     */
    @GetMapping("/features")
    @Operation(summary = "Get available feature files")
    public ResponseEntity<List<String>> getFeatureFiles() {
        log.info("API: Get feature files");
        List<String> features = executionService.scanForFeatureFiles();
        return ResponseEntity.ok(features);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /api/v1/executions/{executionId}
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Returns the full details of a single execution.
     */
    @GetMapping("/{executionId}")
    @Operation(summary = "Get execution details by ID")
    public ResponseEntity<ExecutionResponseDTO> getExecution(
            @Parameter(description = "Unique execution ID, e.g. EXE-20260728-001")
            @PathVariable String executionId) {

        log.info("API: Get execution [{}]", executionId);
        ExecutionHistory history = historyService.findByExecutionId(executionId);
        return ResponseEntity.ok(historyService.toResponseDTO(history));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /api/v1/executions/{executionId}/status
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Returns a lightweight status-only view of an execution.
     * Useful for polling from the React frontend.
     */
    @GetMapping("/{executionId}/status")
    @Operation(summary = "Get lightweight execution status")
    public ResponseEntity<ExecutionStatusDTO> getExecutionStatus(
            @PathVariable String executionId) {

        ExecutionHistory history = historyService.findByExecutionId(executionId);
        return ResponseEntity.ok(historyService.toStatusDTO(history));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /api/v1/executions
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Returns paginated execution history sorted by start time (newest first).
     *
     * <p>Query parameters: {@code page} (0-based), {@code size} (default 20).
     */
    @GetMapping
    @Operation(summary = "Get all executions (paginated)")
    public ResponseEntity<Page<ExecutionResponseDTO>> getAllExecutions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.info("API: Get all executions page={} size={}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<ExecutionResponseDTO> result = historyService.findAll(pageable)
                .map(historyService::toResponseDTO);
        return ResponseEntity.ok(result);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // GET /api/v1/executions/{executionId}/logs
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Returns all captured console log lines for a given execution.
     */
    @GetMapping("/{executionId}/logs")
    @Operation(summary = "Get execution logs")
    public ResponseEntity<List<ExecutionLogDTO>> getExecutionLogs(
            @PathVariable String executionId) {

        log.info("API: Get logs for execution [{}]", executionId);
        // Validate the execution exists first
        historyService.findByExecutionId(executionId);
        List<ExecutionLogDTO> logs = logService.getLogsForExecution(executionId);
        return ResponseEntity.ok(logs);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // POST /api/v1/executions/{executionId}/stop
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Forcibly terminates a running execution.
     *
     * <p>Returns 200 if stopped successfully, 409 if no active process was found.
     */
    @PostMapping("/{executionId}/stop")
    @Operation(summary = "Stop a running execution")
    public ResponseEntity<ExecutionResponseDTO> stopExecution(
            @PathVariable String executionId) {

        log.info("API: Stop execution [{}]", executionId);

        // Verify execution exists
        ExecutionHistory history = historyService.findByExecutionId(executionId);

        boolean stopped = executionService.stopExecution(executionId);
        if (!stopped) {
            throw new BusinessException(
                    "Execution [" + executionId + "] is not currently running and cannot be stopped.");
        }

        // Re-fetch updated state
        history = historyService.findByExecutionId(executionId);
        ExecutionResponseDTO response = historyService.toResponseDTO(history);
        response.setMessage("Execution stopped successfully.");
        return ResponseEntity.ok(response);
    }
}
