package com.project.ReactiveLogSentinel.domain.model;

public record ServiceCatalog(
        Long id,
        String serviceName,
        String teamOwner,
        String onCallEmail,
        String criticalityTier,
        Integer slaMaxLatencyMs,
        String techStack
) {
}
