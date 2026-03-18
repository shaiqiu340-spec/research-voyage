package com.research.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI 配置类
 * 配置 Spring AI 相关的 Bean
 */
@Configuration
public class AiConfig {

    /**
     * 配置 ChatClient Bean
     * 用于与 Ollama 进行对话
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
