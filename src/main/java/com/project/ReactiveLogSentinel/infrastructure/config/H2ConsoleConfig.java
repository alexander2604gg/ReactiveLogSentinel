package com.project.ReactiveLogSentinel.infrastructure.config;

import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;

import java.sql.SQLException;

/**
 * En Spring WebFlux (Netty) no existen Servlets, por lo que la propiedad tradicional
 * spring.h2.console.enabled=true no levanta la consola.
 * Esta configuracion inicia el servidor web ligero de H2 en el puerto 8082.
 */
@Configuration
public class H2ConsoleConfig {

    private static final Logger log = LoggerFactory.getLogger(H2ConsoleConfig.class);
    private static final String H2_CONSOLE_PORT = "8082";

    private Server webServer;

    @EventListener(ContextRefreshedEvent.class)
    public void startH2Console() throws SQLException {
        if (this.webServer == null) {
            this.webServer = Server.createWebServer("-webPort", H2_CONSOLE_PORT, "-tcpAllowOthers").start();
            log.info("Consola grafica H2 iniciada en: http://localhost:{}", H2_CONSOLE_PORT);
        }
    }

    @EventListener(ContextClosedEvent.class)
    public void stopH2Console() {
        if (this.webServer != null) {
            this.webServer.stop();
        }
    }
}
