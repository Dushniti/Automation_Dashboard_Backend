package com.automation.dashboard.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates unique, human-readable execution identifiers.
 *
 * <p>Format: {@code EXE-YYYYMMDD-NNN} where NNN is a zero-padded counter
 * that resets each day. Example: {@code EXE-20260728-001}.
 *
 * <p>Thread-safe via {@link AtomicInteger}.
 */
@Component
public class ExecutionIdGenerator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final AtomicInteger dailyCounter = new AtomicInteger(0);
    private volatile String lastDate = "";

    /**
     * Returns the next unique execution ID.
     *
     * @return formatted execution ID string
     */
    public synchronized String generate() {
        String today = LocalDateTime.now().format(DATE_FORMATTER);

        // Reset counter at day boundary
        if (!today.equals(lastDate)) {
            dailyCounter.set(0);
            lastDate = today;
        }

        int seq = dailyCounter.incrementAndGet();
        return String.format("EXE-%s-%03d", today, seq);
    }
}
