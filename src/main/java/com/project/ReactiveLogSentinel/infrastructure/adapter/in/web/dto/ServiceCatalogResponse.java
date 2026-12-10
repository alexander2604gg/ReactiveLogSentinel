package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto;

public record ServiceCatalogResponse(
        Long id,
        String serviceName,
        String teamOwner,
        String onCallEmail,
        String criticalityTier,
        Integer slaMaxLatencyMs,
        String techStack
) {
}
