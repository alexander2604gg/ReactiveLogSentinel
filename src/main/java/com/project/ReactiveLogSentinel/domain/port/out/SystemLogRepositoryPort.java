package com.project.ReactiveLogSentinel.domain.port.out;

import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface SystemLogRepositoryPort {

    Mono<LogEvent> save(LogEvent logEvent);

    Flux<LogEvent> findAll();

    Mono<LogEvent> findById(Long id);
}
