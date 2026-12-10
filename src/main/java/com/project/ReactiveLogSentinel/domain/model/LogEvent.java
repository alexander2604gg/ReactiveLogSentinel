package com.project.ReactiveLogSentinel.domain.model;

import java.time.LocalDateTime;

public record LogEvent(
        Long id,
        String serviceName,
        String level,
        Integer httpStatus,
        Integer latencyMs,
        String message,
        LocalDateTime createdAt
) {

    public boolean isCriticalOrWarning() {
        return "ERROR".equalsIgnoreCase(level) || "WARN".equalsIgnoreCase(level);
    }

    public boolean isError() {
        return "ERROR".equalsIgnoreCase(level);
    }
}
