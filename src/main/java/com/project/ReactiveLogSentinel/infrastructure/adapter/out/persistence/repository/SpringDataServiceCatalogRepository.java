package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.repository;

import com.project.ReactiveLogSentinel.domain.model.ServiceCatalog;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity.ServiceCatalogEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface SpringDataServiceCatalogRepository extends ReactiveCrudRepository<ServiceCatalogEntity, Long> {

    Mono<ServiceCatalogEntity> findByServiceName(String serviceName);
    Flux<ServiceCatalogEntity> findByServiceNameIn(List<String> serviceNames);
}
