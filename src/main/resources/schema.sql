DROP TABLE IF EXISTS incidents;
DROP TABLE IF EXISTS service_catalog;
DROP TABLE IF EXISTS system_logs;

CREATE TABLE system_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(100) NOT NULL,
    level VARCHAR(20) NOT NULL,
    http_status INT NOT NULL,
    latency_ms INT NOT NULL,
    message VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE service_catalog (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(100) NOT NULL UNIQUE,
    team_owner VARCHAR(100) NOT NULL,
    on_call_email VARCHAR(150) NOT NULL,
    criticality_tier VARCHAR(20) NOT NULL,
    sla_max_latency_ms INT NOT NULL,
    tech_stack VARCHAR(200) NOT NULL
);

CREATE TABLE incidents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(100) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    error_count INT NOT NULL,
    max_latency_ms INT NOT NULL,
    sample_message VARCHAR(1000) NOT NULL,
    team_owner VARCHAR(100) NOT NULL,
    on_call_email VARCHAR(150) NOT NULL,
    ai_diagnosis VARCHAR(4000) NOT NULL,
    status VARCHAR(20) NOT NULL,
    detected_at TIMESTAMP NOT NULL
);
