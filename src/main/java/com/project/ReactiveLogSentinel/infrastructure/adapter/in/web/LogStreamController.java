package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web;

import com.project.ReactiveLogSentinel.domain.port.in.LogStreamUseCase;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto.LogRequest;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto.LogResponse;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.mapper.LogWebMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/logs")
public class LogStreamController {

    private final LogStreamUseCase logStreamUseCase;
    private final LogWebMapper logWebMapper;

    public LogStreamController(LogStreamUseCase logStreamUseCase, LogWebMapper logWebMapper) {
        this.logStreamUseCase = logStreamUseCase;
        this.logWebMapper = logWebMapper;
    }

    @PostMapping("/ingest")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<LogResponse> ingestLog(@Valid @RequestBody LogRequest request) {
        return logStreamUseCase.ingestLog(logWebMapper.toDomain(request))
                .map(logWebMapper::toResponse);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<LogResponse> streamLiveLogs() {
        return logStreamUseCase.streamLiveLogs()
                .map(logWebMapper::toResponse);
    }

    @GetMapping
    public Flux<LogResponse> findAllHistory() {
        return logStreamUseCase.findAllHistory()
                .map(logWebMapper::toResponse);
    }
}
