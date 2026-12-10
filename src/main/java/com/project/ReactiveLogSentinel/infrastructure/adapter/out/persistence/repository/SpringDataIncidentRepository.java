package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.repository;

import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity.IncidentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface SpringDataIncidentRepository extends ReactiveCrudRepository<IncidentEntity, Long> {

    Flux<IncidentEntity> findByStatus(String status);
}
