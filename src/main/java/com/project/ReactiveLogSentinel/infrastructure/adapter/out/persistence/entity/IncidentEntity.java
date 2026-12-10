package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("INCIDENTS")
public record IncidentEntity(
        @Id
        @Column("ID")
        Long id,
        @Column("SERVICE_NAME")
        String serviceName,
        @Column("SEVERITY")
        String severity,
        @Column("ERROR_COUNT")
        Integer errorCount,
        @Column("MAX_LATENCY_MS")
        Integer maxLatencyMs,
        @Column("SAMPLE_MESSAGE")
        String sampleMessage,
        @Column("TEAM_OWNER")
        String teamOwner,
        @Column("ON_CALL_EMAIL")
        String onCallEmail,
        @Column("AI_DIAGNOSIS")
        String aiDiagnosis,
        @Column("STATUS")
        String status,
        @Column("DETECTED_AT")
        LocalDateTime detectedAt
) {
}
