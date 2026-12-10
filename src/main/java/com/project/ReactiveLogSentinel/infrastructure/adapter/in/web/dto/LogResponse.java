package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto;

import java.time.LocalDateTime;

public record LogResponse(
        Long id,
        String serviceName,
        String level,
        Integer httpStatus,
        Integer latencyMs,
        String message,
        LocalDateTime createdAt
) {
}
