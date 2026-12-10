package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.mapper;

import com.project.ReactiveLogSentinel.domain.model.Incident;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity.IncidentEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class IncidentPersistenceMapper {

    public Incident toDomain(IncidentEntity entity) {
        return new Incident(
                entity.id(),
                entity.serviceName(),
                entity.severity(),
                entity.errorCount(),
                entity.maxLatencyMs(),
                entity.sampleMessage(),
                entity.teamOwner(),
                entity.onCallEmail(),
                entity.aiDiagnosis(),
                entity.status(),
                entity.detectedAt()
        );
    }

    public IncidentEntity toEntity(Incident domain) {
        return new IncidentEntity(
                domain.id(),
                domain.serviceName(),
                domain.severity(),
                domain.errorCount(),
                domain.maxLatencyMs(),
                domain.sampleMessage(),
                domain.teamOwner(),
                domain.onCallEmail(),
                domain.aiDiagnosis(),
                domain.status() != null ? domain.status() : "OPEN",
                domain.detectedAt() != null ? domain.detectedAt() : LocalDateTime.now()
        );
    }
}
