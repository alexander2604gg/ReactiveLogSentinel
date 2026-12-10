package com.project.ReactiveLogSentinel.domain.port.out;

import com.project.ReactiveLogSentinel.domain.model.Incident;
import reactor.core.publisher.Flux;

public interface AiDiagnosisBusPort {

    void publish(Incident incident);

    Flux<Incident> asFlux();
}
