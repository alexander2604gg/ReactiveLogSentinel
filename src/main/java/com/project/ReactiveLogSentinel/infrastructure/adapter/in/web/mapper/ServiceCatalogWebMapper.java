package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.mapper;

import com.project.ReactiveLogSentinel.domain.model.ServiceCatalog;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto.ServiceCatalogResponse;
import org.springframework.stereotype.Component;

@Component
public class ServiceCatalogWebMapper {

    public ServiceCatalogResponse toResponse(ServiceCatalog domain) {
        return new ServiceCatalogResponse(
                domain.id(),
                domain.serviceName(),
                domain.teamOwner(),
                domain.onCallEmail(),
                domain.criticalityTier(),
                domain.slaMaxLatencyMs(),
                domain.techStack()
        );
    }
}
