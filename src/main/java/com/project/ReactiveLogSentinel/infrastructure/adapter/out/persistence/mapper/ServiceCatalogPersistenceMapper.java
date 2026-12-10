package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.mapper;

import com.project.ReactiveLogSentinel.domain.model.ServiceCatalog;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity.ServiceCatalogEntity;
import org.springframework.stereotype.Component;

@Component
public class ServiceCatalogPersistenceMapper {

    public ServiceCatalog toDomain(ServiceCatalogEntity entity) {
        return new ServiceCatalog(
                entity.id(),
                entity.serviceName(),
                entity.teamOwner(),
                entity.onCallEmail(),
                entity.criticalityTier(),
                entity.slaMaxLatencyMs(),
                entity.techStack()
        );
    }

    public ServiceCatalogEntity toEntity(ServiceCatalog domain) {
        return new ServiceCatalogEntity(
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
