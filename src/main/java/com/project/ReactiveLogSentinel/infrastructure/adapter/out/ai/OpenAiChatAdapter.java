package com.project.ReactiveLogSentinel.infrastructure.adapter.out.ai;

import com.project.ReactiveLogSentinel.domain.port.out.AiChatPort;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;

@Component
public class OpenAiChatAdapter implements AiChatPort {

    private final ChatClient chatClient;

    public OpenAiChatAdapter(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public Flux<String> sendPrompt(String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content()
                .timeout(Duration.ofSeconds(15))
                .retryWhen(Retry.backoff(2, Duration.ofSeconds(1)))
                .onErrorResume(error -> Flux.just(buildFallbackMarkdown(error)));

    }

    private String buildFallbackMarkdown(Throwable error) {
        return """
            ### ⚠️ Diagnóstico en Modo Contingencia (Fallback)
            - **Estado de IA:** `OFFLINE` (No se pudo conectar con OpenAI)
            - **Causa técnica:** `%s`

            ### 🛠️ Acciones Correctivas de Emergencia
            1. Verificar el estado del microservicio afectado y sus pools de conexión.
            2. Escalar manualmente al ingeniero de guardia indicado en la tarjeta.
            """.formatted(error.getClass().getSimpleName());
    }
}
