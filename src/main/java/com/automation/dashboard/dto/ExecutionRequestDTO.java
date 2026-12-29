package com.automation.dashboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

/**
 * Inbound request body for POST /api/v1/executions/run.
 *
 * <p>Example:
 * <pre>
 * {
 *   "executionType": "TAG",
 *   "executionValue": "@smoke",
 *   "browser": "chrome",
 *   "environment": "qa"
 * }
 * </pre>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionRequestDTO {

    /**
     * Determines which Maven command variant to use.
     * Accepted values: ALL, TAG, FEATURE
     */
    @NotBlank(message = "executionType is required")
    @Pattern(regexp = "ALL|TAG|FEATURE", message = "executionType must be ALL, TAG, or FEATURE")
    private String executionType;

    /**
     * The Cucumber tag (e.g. @smoke) or feature file path.
     * Required when executionType is TAG or FEATURE; ignored for ALL.
     */
    private String executionValue;

    /** Browser to use for this run (e.g. chrome, firefox, edge). Defaults to chrome. */
    @Builder.Default
    private String browser = "chrome";

    /** Target environment (e.g. qa, staging, prod). Defaults to qa. */
    @Builder.Default
    private String environment = "qa";

    /** User or system identity triggering this execution. */
    private String createdBy;
}
