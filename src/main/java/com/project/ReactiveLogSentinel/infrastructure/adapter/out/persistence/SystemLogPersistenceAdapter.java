package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence;

import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import com.project.ReactiveLogSentinel.domain.port.out.SystemLogRepositoryPort;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.mapper.SystemLogPersistenceMapper;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.repository.SpringDataSystemLogRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class SystemLogPersistenceAdapter implements SystemLogRepositoryPort {

    private final SpringDataSystemLogRepository repository;
    private final SystemLogPersistenceMapper mapper;

    public SystemLogPersistenceAdapter(
            SpringDataSystemLogRepository repository,
            SystemLogPersistenceMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Mono<LogEvent> save(LogEvent logEvent) {
        return repository.save(mapper.toEntity(logEvent))
                .map(mapper::toDomain);
    }

    @Override
    public Flux<LogEvent> findAll() {
        return repository.findAll()
                .map(mapper::toDomain);
    }

    @Override
    public Mono<LogEvent> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }
}
