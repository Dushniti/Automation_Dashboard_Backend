package com.automation.dashboard.model;

/**
 * Represents all possible states of an automation execution lifecycle.
 */
public enum ExecutionStatus {

    /** Execution has been queued but not yet started. */
    PENDING,

    /** Execution is currently running. */
    RUNNING,

    /** Execution completed with all tests passing. */
    PASSED,

    /** Execution completed but some tests failed. */
    FAILED,

    /** Execution was manually stopped. */
    STOPPED,

    /** Execution encountered an unexpected error. */
    ERROR
}
