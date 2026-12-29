package com.automation.dashboard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Full execution detail returned after triggering or fetching an execution.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExecutionResponseDTO {

    private Long id;
    private String executionId;
    private String executionType;
    private String executionValue;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalTests;
    private Integer passedTests;
    private Integer failedTests;
    private Long executionDuration;
    private String reportPath;
    private String browser;
    private String environment;
    private String createdBy;
    private LocalDateTime createdAt;

    /** Human-friendly message (e.g. "Execution started successfully"). */
    private String message;
}
