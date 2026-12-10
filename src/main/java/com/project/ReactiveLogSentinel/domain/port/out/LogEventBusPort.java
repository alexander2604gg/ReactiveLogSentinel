package com.project.ReactiveLogSentinel.domain.port.out;

import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import reactor.core.publisher.Flux;

public interface LogEventBusPort {
    void publish(LogEvent logEvent);
    Flux<LogEvent> asFlux();
}
