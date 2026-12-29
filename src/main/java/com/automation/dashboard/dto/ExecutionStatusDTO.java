package com.automation.dashboard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Lightweight status-only response for GET /api/v1/executions/{executionId}.
 *
 * <p>Example:
 * <pre>
 * {
 *   "executionId": "EXE-20260728-001",
 *   "status": "RUNNING",
 *   "startTime": "2026-07-28T13:00:00"
 * }
 * </pre>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExecutionStatusDTO {

    private String executionId;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long executionDuration;
    private Integer totalTests;
    private Integer passedTests;
    private Integer failedTests;
}
