package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.repository;

import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity.SystemLogEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface SpringDataSystemLogRepository extends ReactiveCrudRepository<SystemLogEntity, Long> {

}
