package com.ai_chatbot.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;

@Configuration
public class ChatConfig {

    @Bean
    public SessionService sessionService() {

        return DefaultSessionService.builder()
                .sessionRepository(
                        InMemorySessionRepository.builder().build()
                )
                .build();
    }
}
