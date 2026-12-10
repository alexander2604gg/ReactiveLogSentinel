package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.mapper;

import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto.LogRequest;
import com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto.LogResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class LogWebMapper {

    public LogEvent toDomain(LogRequest request) {
        return new LogEvent(
                null,
                request.serviceName(),
                request.level().toUpperCase(),
                request.httpStatus(),
                request.latencyMs(),
                request.message(),
                request.createdAt() != null ? request.createdAt() : LocalDateTime.now()
        );
    }

    public LogResponse toResponse(LogEvent domain) {
        return new LogResponse(
                domain.id(),
                domain.serviceName(),
                domain.level(),
                domain.httpStatus(),
                domain.latencyMs(),
                domain.message(),
                domain.createdAt()
        );
    }
}
