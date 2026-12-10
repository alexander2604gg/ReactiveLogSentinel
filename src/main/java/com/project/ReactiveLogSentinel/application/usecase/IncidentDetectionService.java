package com.project.ReactiveLogSentinel.application.usecase;

import com.project.ReactiveLogSentinel.domain.model.Incident;
import com.project.ReactiveLogSentinel.domain.model.LogEvent;
import com.project.ReactiveLogSentinel.domain.model.ServiceCatalog;
import com.project.ReactiveLogSentinel.domain.port.in.IncidentDetectionUseCase;
import com.project.ReactiveLogSentinel.domain.port.out.AiChatPort;
import com.project.ReactiveLogSentinel.domain.port.out.AiDiagnosisBusPort;
import com.project.ReactiveLogSentinel.domain.port.out.IncidentRepositoryPort;
import com.project.ReactiveLogSentinel.domain.port.out.LogEventBusPort;
import com.project.ReactiveLogSentinel.domain.port.out.ServiceCatalogRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IncidentDetectionService implements IncidentDetectionUseCase {

    private final LogEventBusPort logEventBusPort;
    private final ServiceCatalogRepositoryPort serviceCatalogRepositoryPort;
    private final AiChatPort aiChatPort;
    private final AiDiagnosisBusPort aiDiagnosisBusPort;
    private final IncidentRepositoryPort incidentRepositoryPort;

    public IncidentDetectionService(
            LogEventBusPort logEventBusPort,
            ServiceCatalogRepositoryPort serviceCatalogRepositoryPort,
            AiChatPort aiChatPort,
            AiDiagnosisBusPort aiDiagnosisBusPort,
            IncidentRepositoryPort incidentRepositoryPort
    ) {
        this.logEventBusPort = logEventBusPort;
        this.serviceCatalogRepositoryPort = serviceCatalogRepositoryPort;
        this.aiChatPort = aiChatPort;
        this.aiDiagnosisBusPort = aiDiagnosisBusPort;
        this.incidentRepositoryPort = incidentRepositoryPort;
        startIncidentDetection();
    }

    @Override
    public void startIncidentDetection() {
        logEventBusPort.asFlux()
                .filter(LogEvent::isCriticalOrWarning)
                .bufferTimeout(5, Duration.ofSeconds(5))
                .flatMap(this::analyzeAndSaveIncident)
                .subscribe(aiDiagnosisBusPort::publish);
    }

    @Override
    public Flux<Incident> streamAiDiagnoses() {
        return aiDiagnosisBusPort.asFlux();
    }

    @Override
    public Flux<Incident> findAllIncidents() {
        return incidentRepositoryPort.findAll();
    }

    @Override
    public Mono<Incident> resolveIncident(Long id) {
        return incidentRepositoryPort.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("No existe el incidente con ID: " + id)))
                .map(incident -> new Incident(
                        incident.id(),
                        incident.serviceName(),
                        incident.severity(),
                        incident.errorCount(),
                        incident.maxLatencyMs(),
                        incident.sampleMessage(),
                        incident.teamOwner(),
                        incident.onCallEmail(),
                        incident.aiDiagnosis(),
                        "RESOLVED",
                        incident.detectedAt()
                ))
                .flatMap(incidentRepositoryPort::save);
    }

    private Mono<Incident> analyzeAndSaveIncident(List<LogEvent> batch) {
        List<String> servicesNames = batch.stream()
                .map(LogEvent::serviceName)
                .distinct()
                .toList();

        return serviceCatalogRepositoryPort.findByServiceNameIn(servicesNames)
                .collectList()
                .flatMap(catalogs -> {
                    String prompt = buildContext(batch, catalogs);
                    return aiChatPort.sendPrompt(prompt)
                            .collect(Collectors.joining(""))
                            .map(aiDiagnosis -> buildIncident(batch, catalogs, aiDiagnosis));
                })
                .flatMap(incidentRepositoryPort::save);
    }

    private Incident buildIncident(List<LogEvent> batch, List<ServiceCatalog> catalogs, String aiDiagnosis) {
        LogEvent firstLog = batch.getFirst();
        ServiceCatalog primaryCatalog = catalogs.isEmpty() ? null : catalogs.getFirst();
        String severity = batch.stream().anyMatch(LogEvent::isError) ? "CRITICAL" : "WARNING";
        int maxLatency = batch.stream().mapToInt(LogEvent::latencyMs).max().orElse(0);

        return new Incident(
                null,
                firstLog.serviceName(),
                severity,
                batch.size(),
                maxLatency,
                firstLog.message(),
                primaryCatalog != null ? primaryCatalog.teamOwner() : "Unknown Team",
                primaryCatalog != null ? primaryCatalog.onCallEmail() : "sre@sentinel.io",
                aiDiagnosis,
                "OPEN",
                LocalDateTime.now()
        );
    }

    private String buildContext(List<LogEvent> batch, List<ServiceCatalog> serviceCatalogs) {
        String servicesInfo = serviceCatalogs.stream()
                .map(catalog -> """
                    - Servicio: %s | Equipo: %s (%s) | SLA: %dms | Stack: %s
                    """.formatted(
                        catalog.serviceName(),
                        catalog.teamOwner(),
                        catalog.onCallEmail(),
                        catalog.slaMaxLatencyMs(),
                        catalog.techStack()
                ))
                .collect(Collectors.joining("\n"));

        String logsInfo = batch.stream()
                .map(log -> """
                    - [%s] %s (HTTP %d, %dms): %s
                    """.formatted(
                        log.level(),
                        log.serviceName(),
                        log.httpStatus(),
                        log.latencyMs(),
                        log.message()
                ))
                .collect(Collectors.joining("\n"));

        String prompt = """
            =========================================
            INCIDENTE DETECTADO (%d eventos en 5s)
            =========================================

            MICROSERVICIOS Y RESPONSABLES:
            %s

            LOGS CAPTURADOS EN LA VENTANA:
            %s

            =========================================

            Eres un Ingeniero SRE Senior. Analiza este incidente agrupado y responde SIEMPRE en formato Markdown limpio y estructurado usando exactamente estas secciones:

            ### 🚨 Resumen del Incidente
            - **Servicios afectados:** ...
            - **Equipo responsable:** ...
            - **Severidad:** `CRITICAL` / `HIGH` / `MEDIUM`

            ### 🔍 Causa Raíz Probable
            Explica de forma concisa qué falló considerando el Stack tecnológico y el SLA.

            ### 💥 Impacto en el Sistema
            Explica qué operaciones están afectadas.

            ### 🛠️ Acciones Correctivas Inmediatas
            1. Paso técnico concreto 1...
            2. Paso técnico concreto 2...
            """;

        return prompt.formatted(batch.size(), servicesInfo, logsInfo);
    }
}
