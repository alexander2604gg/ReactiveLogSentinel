package com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.mapper;

import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import com.project.ReactiveLogSentinel.infrastructure.adapter.out.persistence.entity.SystemLogEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SystemLogPersistenceMapper {

    public LogEvent toDomain(SystemLogEntity entity) {
        return new LogEvent(
                entity.id(),
                entity.serviceName(),
                entity.level(),
                entity.httpStatus(),
                entity.latencyMs(),
                entity.message(),
                entity.createdAt()
        );
    }

    public SystemLogEntity toEntity(LogEvent domain) {
        return new SystemLogEntity(
                domain.id(),
                domain.serviceName(),
                domain.level(),
                domain.httpStatus(),
                domain.latencyMs(),
                domain.message(),
                domain.createdAt() != null ? domain.createdAt() : LocalDateTime.now()
        );
    }
}
