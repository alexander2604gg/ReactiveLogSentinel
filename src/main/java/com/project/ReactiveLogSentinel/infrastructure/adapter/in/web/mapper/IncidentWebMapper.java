package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.mapper;

import com.project.ReactiveLogSentinel.domain.model.Incident;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto.IncidentResponse;
import org.springframework.stereotype.Component;

@Component
public class IncidentWebMapper {

    public IncidentResponse toResponse(Incident domain) {
        return new IncidentResponse(
                domain.id(),
                domain.serviceName(),
                domain.severity(),
                domain.errorCount(),
                domain.maxLatencyMs(),
                domain.sampleMessage(),
                domain.teamOwner(),
                domain.onCallEmail(),
                domain.aiDiagnosis(),
                domain.status(),
                domain.detectedAt()
        );
    }
}
