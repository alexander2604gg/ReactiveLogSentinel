package com.project.ReactiveLogSentinel.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record LogRequest(
        @NotBlank(message = "El nombre del microservicio es obligatorio")
        String serviceName,

        @NotBlank(message = "El nivel del log (INFO, WARN, ERROR) es obligatorio")
        String level,

        @NotNull(message = "El codigo de estado HTTP es obligatorio")
        Integer httpStatus,

        @NotNull(message = "La latencia en milisegundos es obligatoria")
        Integer latencyMs,

        @NotBlank(message = "El mensaje del log es obligatorio")
        String message,

        LocalDateTime createdAt
) {
}
