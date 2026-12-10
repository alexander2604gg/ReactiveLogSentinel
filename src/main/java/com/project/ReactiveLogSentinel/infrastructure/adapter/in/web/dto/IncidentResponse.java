package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto;

import java.time.LocalDateTime;

public record IncidentResponse(
        Long id,
        String serviceName,
        String severity,
        Integer errorCount,
        Integer maxLatencyMs,
        String sampleMessage,
        String teamOwner,
        String onCallEmail,
        String aiDiagnosis,
        String status,
        LocalDateTime detectedAt
) {
}
