package com.project.ReactiveLogSentinel.domain.port.out;

import com.project.ReactiveLogSentinel.domain.model.ServiceCatalog;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ServiceCatalogRepositoryPort {

    Flux<ServiceCatalog> findAll();

    Mono<ServiceCatalog> findByServiceName(String serviceName);

    Flux<ServiceCatalog> findByServiceNameIn(List<String> serviceNames);
}
