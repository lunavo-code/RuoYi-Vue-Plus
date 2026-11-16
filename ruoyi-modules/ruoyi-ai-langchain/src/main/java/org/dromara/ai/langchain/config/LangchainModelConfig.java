package org.dromara.ai.langchain.config;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.extern.slf4j.Slf4j;
import org.dromara.ai.langchain.service.AssistantService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@Slf4j
public class LangchainModelConfig {
    private static final String MODEL_NAME = "qwen3.8-2.4t-a95b";
    private static final String BASE_URL = "https://maas.qianwenaiapi.com/compatible-mode/v1";
    private static final String API_KEY = System.getenv("ALIYUN_API_KEY");

    @Bean
    public AssistantService assistantService(ChatModel chatModel, StreamingChatModel streamingChatModel,
                                             ChatMemoryStore chatMemoryStore) {
        return AiServices.builder(AssistantService.class)
            .chatModel(chatModel)
            .streamingChatModel(streamingChatModel)
            .chatMemoryProvider(memoryId -> MessageWindowChatMemory.builder()
                .id(memoryId)
                .maxMessages(10)
                .chatMemoryStore(chatMemoryStore)
                .build())
            .build();
    }

    @Bean
    public ChatModel openAiChatModel(List<ChatModelListener> chatModelListener) {
        log.info("构建openAiChatModel");
        return OpenAiChatModel.builder()
            .modelName(MODEL_NAME)
            .baseUrl(BASE_URL)
            .apiKey(API_KEY)
            .listeners(chatModelListener)
//            .logRequests(true)
//            .logResponses(true)
            .build();
    }

    @Bean
    public StreamingChatModel openAiStreamingChatModel(List<ChatModelListener> chatModelListener) {
        log.info("构建openAiStreamingChatModel");
        return OpenAiStreamingChatModel.builder()
            .modelName(MODEL_NAME)
            .baseUrl(BASE_URL)
            .apiKey(API_KEY)
            .listeners(chatModelListener)
//            .logRequests(true)
//            .logResponses(true)
            .build();
    }

    /**
     * 启用可观测性
     */
    @Bean
    public ChatModelListener chatModelListener() {
        log.info("构建ChatModelListener");
        return new ChatModelListener() {
            @Override
            public void onError(ChatModelErrorContext errorContext) {
                ChatModelListener.super.onError(errorContext);
                log.info("onError(): {}", errorContext.error().getMessage());
            }
        };
    }

//    @Bean
//    public ChatMemory chatMemory(ChatMemoryStore chatMemoryStore) {
//        return MessageWindowChatMemory.builder()
//            .id("12345")
//            .maxMessages(10)
//            .chatMemoryStore(chatMemoryStore)
//            .build();
//    }

//    @Bean
//    public Map<String, List<BaseTool>> toolMap(List<BaseTool> toolList) {
//        for (BaseTool baseTool : toolList) {
//            List<ToolSpecification> toolSpecifications = ToolSpecifications.toolSpecificationsFrom(baseTool);
//            toolSpecifications.forEach(i -> {
//                Map<String, Object> metadata = i.metadata();
//                metadata.forEach((k, v) -> System.out.println(k + ": " + v));
//            });
//        }
//    }
}
