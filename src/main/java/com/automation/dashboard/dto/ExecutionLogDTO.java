package com.automation.dashboard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Represents a single captured log line for GET /api/v1/executions/{executionId}/logs.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExecutionLogDTO {

    private Long id;
    private String executionId;
    private String logLine;
    private LocalDateTime createdAt;
}
