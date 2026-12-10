package com.project.ReactiveLogSentinel.domain.port.in;

import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LogStreamUseCase {

    Mono<LogEvent> ingestLog(LogEvent logEvent);
    Flux<LogEvent> streamLiveLogs();
    Flux<LogEvent> findAllHistory();
}
