package com.project.ReactiveLogSentinel.domain.port.out;

import com.project.ReactiveLogSentinel.domain.model.Incident;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IncidentRepositoryPort {

    Mono<Incident> save(Incident incident);

    Flux<Incident> findAll();

    Flux<Incident> findByStatus(String status);

    Mono<Incident> findById(Long id);
}
