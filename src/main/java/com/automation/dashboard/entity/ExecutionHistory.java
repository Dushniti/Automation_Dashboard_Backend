package com.automation.dashboard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Persists a record of each automation test execution, including
 * runtime metrics, status, and the generated Cucumber report path.
 */
@Entity
@Table(name = "execution_history", indexes = {
        @Index(name = "idx_execution_id", columnList = "executionId"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_start_time", columnList = "startTime")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique human-readable identifier, e.g. EXE-20260728-001. */
    @Column(nullable = false, unique = true, length = 50)
    private String executionId;

    /** One of: ALL, TAG, FEATURE. */
    @Column(nullable = false, length = 20)
    private String executionType;

    /** The tag value (@smoke) or feature file path, or null for ALL. */
    @Column(length = 500)
    private String executionValue;

    /** Current lifecycle status (uses {@link com.automation.dashboard.model.ExecutionStatus} name). */
    @Column(nullable = false, length = 20)
    private String status;

    /** When the execution was triggered. */
    @Column(nullable = false)
    private LocalDateTime startTime;

    /** When the execution finished (null while RUNNING). */
    private LocalDateTime endTime;

    /** Total number of Cucumber scenarios. */
    private Integer totalTests;

    /** Number of passing scenarios. */
    private Integer passedTests;

    /** Number of failing scenarios. */
    private Integer failedTests;

    /** Wall-clock duration in seconds. */
    private Long executionDuration;

    /** File-system path to the generated HTML/JSON report. */
    @Column(length = 1000)
    private String reportPath;

    /** Browser used for this execution (e.g. chrome, firefox). */
    @Column(length = 30)
    private String browser;

    /** Target environment (e.g. qa, staging, prod). */
    @Column(length = 30)
    private String environment;

    /** Username or system identity that triggered the execution. */
    @Column(length = 100)
    private String createdBy;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
