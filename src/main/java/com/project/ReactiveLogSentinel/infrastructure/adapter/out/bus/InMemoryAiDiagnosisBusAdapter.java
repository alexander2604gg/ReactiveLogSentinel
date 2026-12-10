package com.project.ReactiveLogSentinel.infrastructure.adapter.out.bus;

import com.project.ReactiveLogSentinel.domain.model.Incident;
import com.project.ReactiveLogSentinel.domain.port.out.AiDiagnosisBusPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class InMemoryAiDiagnosisBusAdapter implements AiDiagnosisBusPort {

    // autoCancel = false evita que el Sink muera cuando el navegador se recarga (F5) y los suscriptores bajan a 0
    private final Sinks.Many<Incident> sink = Sinks.many().multicast().onBackpressureBuffer(256, false);

    @Override
    public void publish(Incident incident) {
        sink.tryEmitNext(incident);
    }

    @Override
    public Flux<Incident> asFlux() {
        return sink.asFlux();
    }
}
