package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence;

import com.project.ReactiveLogSentinel.domain.model.Incident;
import com.project.ReactiveLogSentinel.domain.port.out.IncidentRepositoryPort;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.mapper.IncidentPersistenceMapper;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.repository.SpringDataIncidentRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class IncidentPersistenceAdapter implements IncidentRepositoryPort {

    private final SpringDataIncidentRepository repository;
    private final IncidentPersistenceMapper mapper;

    public IncidentPersistenceAdapter(
            SpringDataIncidentRepository repository,
            IncidentPersistenceMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Mono<Incident> save(Incident incident) {
        return repository.save(mapper.toEntity(incident))
                .map(mapper::toDomain);
    }

    @Override
    public Flux<Incident> findAll() {
        return repository.findAll()
                .map(mapper::toDomain);
    }

    @Override
    public Flux<Incident> findByStatus(String status) {
        return repository.findByStatus(status)
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Incident> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }
}
