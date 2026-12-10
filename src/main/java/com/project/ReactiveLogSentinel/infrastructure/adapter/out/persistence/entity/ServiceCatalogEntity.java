package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("SERVICE_CATALOG")
public record ServiceCatalogEntity(
        @Id
        @Column("ID")
        Long id,
        @Column("SERVICE_NAME")
        String serviceName,
        @Column("TEAM_OWNER")
        String teamOwner,
        @Column("ON_CALL_EMAIL")
        String onCallEmail,
        @Column("CRITICALITY_TIER")
        String criticalityTier,
        @Column("SLA_MAX_LATENCY_MS")
        Integer slaMaxLatencyMs,
        @Column("TECH_STACK")
        String techStack
) {
}
