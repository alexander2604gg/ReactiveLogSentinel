package com.project.ReactiveLogSentinel.infrastructure.adapter.out.bus;

import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import com.project.ReactiveLogSentinel.domain.port.out.LogEventBusPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class InMemoryLogEventBusAdapter implements LogEventBusPort {

    // autoCancel = false mantiene vivo el Sink aunque todos los clientes cierren o recarguen la pestaña
    private final Sinks.Many<LogEvent> sink = Sinks.many().multicast().onBackpressureBuffer(256, false);

    @Override
    public void publish(LogEvent logEvent) {
        sink.tryEmitNext(logEvent);
    }

    @Override
    public Flux<LogEvent> asFlux() {
        return sink.asFlux();
    }
}
