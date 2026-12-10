package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence;

import com.project.ReactiveLogSentinel.domain.model.ServiceCatalog;
import com.project.ReactiveLogSentinel.domain.port.out.ServiceCatalogRepositoryPort;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.mapper.ServiceCatalogPersistenceMapper;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.repository.SpringDataServiceCatalogRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class ServiceCatalogPersistenceAdapter implements ServiceCatalogRepositoryPort {

    private final SpringDataServiceCatalogRepository repository;
    private final ServiceCatalogPersistenceMapper mapper;

    public ServiceCatalogPersistenceAdapter(
            SpringDataServiceCatalogRepository repository,
            ServiceCatalogPersistenceMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Flux<ServiceCatalog> findAll() {
        return repository.findAll()
                .map(mapper::toDomain);
    }

    @Override
    public Mono<ServiceCatalog> findByServiceName(String serviceName) {
        return repository.findByServiceName(serviceName)
                .map(mapper::toDomain);
    }

    @Override
    public Flux<ServiceCatalog> findByServiceNameIn(List<String> serviceNames) {
        return repository.findByServiceNameIn(serviceNames)
                .map(mapper::toDomain);
    }
}
