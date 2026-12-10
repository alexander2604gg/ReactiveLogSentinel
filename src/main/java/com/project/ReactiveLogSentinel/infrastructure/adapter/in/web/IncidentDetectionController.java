package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web;

import com.project.ReactiveLogSentinel.domain.port.in.IncidentDetectionUseCase;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto.IncidentResponse;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.mapper.IncidentWebMapper;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/incidents")
public class IncidentDetectionController {

    private final IncidentDetectionUseCase incidentDetectionUseCase;
    private final IncidentWebMapper incidentWebMapper;

    public IncidentDetectionController(
            IncidentDetectionUseCase incidentDetectionUseCase,
            IncidentWebMapper incidentWebMapper
    ) {
        this.incidentDetectionUseCase = incidentDetectionUseCase;
        this.incidentWebMapper = incidentWebMapper;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<IncidentResponse> streamAiDiagnoses() {
        return incidentDetectionUseCase.streamAiDiagnoses()
                .map(incidentWebMapper::toResponse);
    }

    @GetMapping
    public Flux<IncidentResponse> findAllIncidents() {
        return incidentDetectionUseCase.findAllIncidents()
                .map(incidentWebMapper::toResponse);
    }

    @PatchMapping("/{id}/resolve")
    public Mono<IncidentResponse> resolveIncident(@PathVariable Long id) {
        return incidentDetectionUseCase.resolveIncident(id)
                .map(incidentWebMapper::toResponse);
    }
}
