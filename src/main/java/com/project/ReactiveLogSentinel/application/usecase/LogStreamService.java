package com.project.ReactiveLogSentinel.application.usecase;

import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import com.project.ReactiveLogSentinel.domain.port.in.LogStreamUseCase;
import com.project.ReactiveLogSentinel.domain.port.out.LogEventBusPort;
import com.project.ReactiveLogSentinel.domain.port.out.SystemLogRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class LogStreamService implements LogStreamUseCase {

    private final SystemLogRepositoryPort systemLogRepositoryPort;
    private final LogEventBusPort logEventBusPort;

    public LogStreamService(SystemLogRepositoryPort systemLogRepositoryPort, LogEventBusPort logEventBusPort) {
        this.systemLogRepositoryPort = systemLogRepositoryPort;
        this.logEventBusPort = logEventBusPort;
    }

    @Override
    public Mono<LogEvent> ingestLog(LogEvent logEvent) {
        return systemLogRepositoryPort.save(logEvent)
                .doOnNext(logEventBusPort::publish);
    }
    @Override
    public Flux<LogEvent> streamLiveLogs() {
        return logEventBusPort.asFlux();
    }

    @Override
    public Flux<LogEvent> findAllHistory() {
        return systemLogRepositoryPort.findAll();
    }

}
