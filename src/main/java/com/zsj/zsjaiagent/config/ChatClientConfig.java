package com.zsj.zsjaiagent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.rag.enabled", havingValue = "true")
public class ChatClientConfig {

    @Bean
    ChatClient chatClient(ChatModel dashscopeChatModel) {
        return ChatClient.create(dashscopeChatModel);
    }
}
