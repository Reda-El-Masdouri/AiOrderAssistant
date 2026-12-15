package com.myapp.firstiaappwithollama.config;

import com.myapp.firstiaappwithollama.service.OrderAssistant;
import com.myapp.firstiaappwithollama.tool.OrderTools;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderAssistantConfig {
    @Bean
    OrderAssistant orderAssistant(
            ChatModel chatModel,
            OrderTools orderTools,
            ContentRetriever contentRetriever
    ) {
        return AiServices.builder(OrderAssistant.class)
                .chatModel(chatModel)
                .tools(orderTools)
                .contentRetriever(contentRetriever)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(20))
                .build();
    }
}
