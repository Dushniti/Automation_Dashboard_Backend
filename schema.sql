-- ============================================================
-- AutomationDashboard - MySQL Schema
-- Database: automation_dashboard
-- ============================================================

CREATE DATABASE IF NOT EXISTS automation_dashboard
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE automation_dashboard;

-- ─── execution_history ────────────────────────────────────────────────────────
-- Stores one record per automation run with full lifecycle metadata.

CREATE TABLE IF NOT EXISTS execution_history (
    id                  BIGINT          NOT NULL AUTO_INCREMENT,
    execution_id        VARCHAR(50)     NOT NULL,
    execution_type      VARCHAR(20)     NOT NULL COMMENT 'ALL | TAG | FEATURE',
    execution_value     VARCHAR(500)    NULL      COMMENT 'Tag string or feature path',
    status              VARCHAR(20)     NOT NULL  COMMENT 'PENDING | RUNNING | PASSED | FAILED | STOPPED | ERROR',
    start_time          DATETIME        NOT NULL,
    end_time            DATETIME        NULL,
    total_tests         INT             NULL,
    passed_tests        INT             NULL,
    failed_tests        INT             NULL,
    execution_duration  BIGINT          NULL      COMMENT 'Wall-clock duration in seconds',
    report_path         VARCHAR(1000)   NULL      COMMENT 'Path to generated Cucumber HTML report',
    browser             VARCHAR(30)     NULL      DEFAULT 'chrome',
    environment         VARCHAR(30)     NULL      DEFAULT 'qa',
    created_by          VARCHAR(100)    NULL      DEFAULT 'SYSTEM',
    created_at          DATETIME        NOT NULL  DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_execution_id  (execution_id),
    INDEX idx_status            (status),
    INDEX idx_start_time        (start_time),
    INDEX idx_execution_type    (execution_type),
    INDEX idx_created_at        (created_at)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COMMENT='One record per automation test execution run';


-- ─── execution_log ────────────────────────────────────────────────────────────
-- Stores individual console log lines streamed from the Maven process.

CREATE TABLE IF NOT EXISTS execution_log (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    execution_id    VARCHAR(50) NOT NULL COMMENT 'FK → execution_history.execution_id',
    log_line        TEXT        NOT NULL COMMENT 'Single line of stdout/stderr output',
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_log_execution_id  (execution_id),
    INDEX idx_log_created_at    (created_at),

    CONSTRAINT fk_log_execution_id
        FOREIGN KEY (execution_id)
        REFERENCES execution_history (execution_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COMMENT='Console log lines captured per execution run';


-- ─── Sample seed data (optional, remove in production) ────────────────────────

INSERT INTO execution_history (
    execution_id, execution_type, execution_value, status,
    start_time, end_time, total_tests, passed_tests, failed_tests,
    execution_duration, browser, environment, created_by
) VALUES (
    'EXE-20260728-001', 'TAG', '@smoke', 'PASSED',
    '2026-07-28 08:00:00', '2026-07-28 08:05:30', 10, 10, 0,
    330, 'chrome', 'qa', 'admin'
);

INSERT INTO execution_log (execution_id, log_line) VALUES
    ('EXE-20260728-001', '[INFO] Scanning for projects...'),
    ('EXE-20260728-001', '[INFO] --- maven-surefire-plugin:3.1.2:test ---'),
    ('EXE-20260728-001', '[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0'),
    ('EXE-20260728-001', '[INFO] BUILD SUCCESS');
