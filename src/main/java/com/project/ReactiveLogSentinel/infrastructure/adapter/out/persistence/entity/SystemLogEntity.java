package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("SYSTEM_LOGS")
public record SystemLogEntity(
        @Id
        @Column("ID")
        Long id,
        @Column("SERVICE_NAME")
        String serviceName,
        @Column("LEVEL")
        String level,
        @Column("HTTP_STATUS")
        Integer httpStatus,
        @Column("LATENCY_MS")
        Integer latencyMs,
        @Column("MESSAGE")
        String message,
        @Column("CREATED_AT")
        LocalDateTime createdAt
) {
}
