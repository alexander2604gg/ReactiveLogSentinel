package com.project.ReactiveLogSentinel.domain.model;

import java.time.LocalDateTime;

public record Incident(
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
