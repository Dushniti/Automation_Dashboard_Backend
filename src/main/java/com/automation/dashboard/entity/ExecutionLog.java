package com.automation.dashboard.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Stores individual console log lines captured during an automation execution.
 * Each row represents one line of stdout/stderr output from the Maven process.
 */
@Entity
@Table(name = "execution_log", indexes = {
        @Index(name = "idx_log_execution_id", columnList = "executionId"),
        @Index(name = "idx_log_created_at", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** References the parent {@link ExecutionHistory#executionId}. */
    @Column(nullable = false, length = 50)
    private String executionId;

    /** A single line of console output from the Maven/Cucumber process. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String logLine;

    /** Timestamp at which this log line was captured and persisted. */
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
