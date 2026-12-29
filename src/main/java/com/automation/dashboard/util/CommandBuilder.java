package com.automation.dashboard.util;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the Maven command list to be passed to {@link ProcessBuilder}
 * based on execution type and runtime parameters.
 *
 * <p>
 * Supported execution types:
 * <ul>
 * <li>{@code ALL} → {@code mvn clean test -Dbrowser=X -Denvironment=Y}</li>
 * <li>{@code TAG} → {@code mvn test -Dcucumber.filter.tags="@smoke" ...}</li>
 * <li>{@code FEATURE} →
 * {@code mvn test -Dcucumber.features="path/to/Feature.feature" ...}</li>
 * </ul>
 */
@Component
public class CommandBuilder {

    /**
     * Builds the command token list for {@link ProcessBuilder}.
     *
     * @param executionType  ALL, TAG, or FEATURE
     * @param executionValue the tag string or feature path (ignored for ALL)
     * @param browser        browser name (e.g. chrome)
     * @param environment    environment name (e.g. qa)
     * @return ordered list of command tokens
     */
    public List<String> build(String executionType,
            String executionValue,
            String browser,
            String environment) {

        List<String> command = new ArrayList<>();

        // Use mvn.cmd on Windows, mvn on Unix
        String mvn = isWindows() ? "mvn.cmd" : "mvn";

        switch (executionType.toUpperCase()) {

            case "ALL" -> {
                command.add(mvn);
                command.add("clean");
                command.add("test");
            }

            case "TAG" -> {
                command.add(mvn);
                command.add("test");
                command.add("-Dcucumber.filter.tags=" + sanitize(executionValue));
            }

            case "FEATURE" -> {
                command.add(mvn);
                command.add("test");
                command.add("-Dcucumber.features=" + sanitize(executionValue));
            }

            default -> throw new IllegalArgumentException(
                    "Unknown executionType: " + executionType);
        }

        // Append browser and environment system properties
        if (StringUtils.hasText(browser)) {
            command.add("-Dbrowser=" + browser);
        }
        if (StringUtils.hasText(environment)) {
            command.add("-Denvironment=" + environment);
        }

        return command;
    }

    /** Strips surrounding quotes to prevent double-quoting in ProcessBuilder. */
    private String sanitize(String value) {
        if (!StringUtils.hasText(value))
            return "";
        return value.trim().replace("\"", "");
    }

    private boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
}
