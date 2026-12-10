package com.project.ReactiveLogSentinel.domain.port.out;

import reactor.core.publisher.Flux;

public interface AiChatPort {

    Flux<String> sendPrompt(String message);
}
