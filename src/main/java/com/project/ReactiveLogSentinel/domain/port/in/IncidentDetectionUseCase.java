package com.project.ReactiveLogSentinel.domain.port.in;

import com.project.ReactiveLogSentinel.domain.model.Incident;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IncidentDetectionUseCase {

    void startIncidentDetection();

    Flux<Incident> streamAiDiagnoses();

    Flux<Incident> findAllIncidents();

    Mono<Incident> resolveIncident(Long id);
}
