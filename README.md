# 🚀 ReactiveLogSentinel AI

> **Real-Time Microservices Log & Error Intelligence Engine** construido con **Spring WebFlux**, **Project Reactor**, **Spring Data R2DBC**, **Spring AI (OpenAI)** y **Arquitectura Hexagonal**.

---

## ✨ ¿Qué resuelve?

En arquitecturas de microservicios, una caída puntual genera ráfagas de decenas de logs de error en pocos segundos. Analizar cada error de forma aislada satura las cuotas de IA y dificulta encontrar la causa raíz.

**ReactiveLogSentinel AI** procesa logs en tiempo real de forma 100% no bloqueante:

1. **Ingesta & Hot Stream (`Sinks.Many`):** Recibe logs vía HTTP, los persiste en **H2 R2DBC** y los distribuye al instante mediante `Sinks.many().multicast()` hacia múltiples suscriptores sin bloquear hilos de Netty.
2. **Detección por Ventanas de Tiempo (`.bufferTimeout`):** Filtra eventos `WARN` / `ERROR` y los agrupa en ventanas de **5 eventos o 5 segundos** antes de consultar a la IA.
3. **Enriquecimiento Contextual sin N+1:** Consulta el catálogo de microservicios (`SERVICE_CATALOG`) en una sola query batch (`WHERE IN`) para adjuntar equipo responsable, correo on-call, SLA y stack tecnológico.
4. **Diagnóstico SRE con Spring AI + Resiliencia Reactiva:** Envía el contexto enriquecido a OpenAI (`gpt-4o-mini`), protegido con `.timeout(15s)`, `.retryWhen(Retry.backoff(...))` y `.onErrorResume(...)` en modo contingencia.
5. **Persistencia y Ciclo de Vida de Incidentes:** Guarda cada incidente diagnosticado en `INCIDENTS` (`OPEN` / `RESOLVED`) y lo transmite en vivo al **SRE Radar Dashboard** vía **Server-Sent Events (SSE)**.

---

## 🏗️ Arquitectura Hexagonal (Ports & Adapters)

```text
src/main/java/com/project/ReactiveLogSentinel
├── domain
│   ├── model               # Modelos puros (LogEvent, ServiceCatalog, Incident)
│   └── port
│       ├── in              # Casos de uso (LogStreamUseCase, IncidentDetectionUseCase)
│       └── out             # Puertos de salida (SystemLogRepositoryPort, ServiceCatalogRepositoryPort,
│                           #   IncidentRepositoryPort, LogEventBusPort, AiDiagnosisBusPort, AiChatPort)
├── application
│   └── usecase             # Orquestación reactiva (LogStreamService, IncidentDetectionService)
└── infrastructure
    ├── adapter
    │   ├── in.web          # Controladores WebFlux/SSE, DTOs y Web Mappers
    │   └── out
    │       ├── ai          # OpenAiChatAdapter (Spring AI + timeout/retry/fallback)
    │       ├── bus         # InMemoryLogEventBusAdapter & InMemoryAiDiagnosisBusAdapter (Sinks.Many)
    │       └── persistence # Entidades R2DBC, Repositorios, Adaptadores y Persistence Mappers
    └── config              # H2ConsoleConfig (puerto 8082) y WebStaticConfig
```

```mermaid
flowchart LR
    POST["POST /api/logs/ingest"] --> R2DBC_LOG["H2 R2DBC (SYSTEM_LOGS)"]
    POST --> SINK1["Sinks.Many<LogEvent>"]
    SINK1 --> SSE1["GET /api/logs/stream (SSE)"]
    SINK1 --> DETECTOR[".filter(WARN/ERROR)\n.bufferTimeout(5, 5s)"]
    DETECTOR --> CATALOG["SERVICE_CATALOG (WHERE IN)"]
    CATALOG --> AI["Spring AI (OpenAI)\ntimeout + retryWhen + fallback"]
    AI --> R2DBC_INC["H2 R2DBC (INCIDENTS)"]
    R2DBC_INC --> SINK2["Sinks.Many<Incident>"]
    SINK2 --> SSE2["GET /api/incidents/stream (SSE)"]
```

---

## 🛠️ Stack Tecnológico

- **Java 25** & **Spring Boot 4.2.0**
- **Spring WebFlux** & **Project Reactor** (`Mono`, `Flux`, `Sinks.Many`, `bufferTimeout`, `Retry.backoff`)
- **Spring Data R2DBC** + **H2 Database** (con consola web embebida en Netty)
- **Spring AI (`2.0.1`)** — `spring-ai-starter-model-openai` (`gpt-4o-mini`)
- **Frontend SRE Radar** — HTML, CSS & JavaScript puro conectado por `EventSource` (SSE)

---

## 🚀 Cómo ejecutarlo localmente

### 1. Configurar la API Key de OpenAI
Define la variable de entorno `OPENAI_API_KEY` antes de iniciar la aplicación (nunca guardes tu clave real en `application.properties`):

```bash
export OPENAI_API_KEY="sk-..."
```

### 2. Ejecutar con Maven
```bash
./mvnw spring-boot:run
```

### 3. Accesos rápidos
- **SRE Radar Dashboard (Frontend en vivo):** `http://localhost:8080`
- **Consola gráfica H2:** `http://localhost:8082`
  - **JDBC URL:** `jdbc:h2:mem:sentineldb`
  - **User Name:** `sa` *(sin contraseña)*

---

## 📡 Endpoints principales

| Método | Ruta | Tipo | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/logs/ingest` | JSON | Ingesta un log, lo guarda en `SYSTEM_LOGS` y lo publica al bus `Sinks.Many`. |
| `GET` | `/api/logs/stream` | SSE | Stream en tiempo real de los logs entrantes. |
| `GET` | `/api/logs` | JSON | Lista el historial de logs almacenados en H2. |
| `GET` | `/api/incidents/stream` | SSE | Stream en tiempo real de incidentes diagnosticados por la IA. |
| `GET` | `/api/incidents` | JSON | Lista todos los incidentes guardados en `INCIDENTS`. |
| `PATCH` | `/api/incidents/{id}/resolve` | JSON | Cambia el estado de un incidente de `OPEN` a `RESOLVED`. |

### Ejemplo de prueba (`POST /api/logs/ingest`)
```bash
curl -X POST http://localhost:8080/api/logs/ingest \
  -H "Content-Type: application/json" \
  -d '{
    "serviceName": "payments-service",
    "level": "ERROR",
    "httpStatus": 504,
    "latencyMs": 5000,
    "message": "java.net.SocketTimeoutException: Read timed out calling Stripe API after 5000ms"
  }'
```

Al instante verás el log aparecer en la línea de tiempo de `http://localhost:8080` con estado `⏳ Ventana 5s • Analizando...`, y tras 5 segundos aparecerá correlacionado con su **Incidente #ID** y el diagnóstico SRE generado en Markdown.

---

## 👤 Autor

**Alexander Saul Huamanchumo Gordillo** — Backend Developer  
[LinkedIn](https://www.linkedin.com/in/alexhuamanchumo) • [GitHub](https://github.com/alexander2604gg)
