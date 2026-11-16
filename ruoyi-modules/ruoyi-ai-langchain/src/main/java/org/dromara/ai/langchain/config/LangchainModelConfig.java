package org.dromara.ai.langchain.config;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import lombok.extern.slf4j.Slf4j;
import org.dromara.ai.langchain.common.LangchainPersistentChatMemoryStore;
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
    public ChatModel openAiChatModel(List<ChatModelListener> chatModelListener) {
        log.info("构建openAiChatModel");
        return OpenAiChatModel.builder()
            .modelName(MODEL_NAME)
            .baseUrl(BASE_URL)
            .apiKey(API_KEY)
            .listeners(chatModelListener)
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
            .build();
    }

//    @Bean
//    public LanguageModel openaiLanguageModel() {
//        log.info("构建openaiLanguageModel");
//        return OpenAiLanguageModel.builder()
//            .modelName(MODEL_NAME)
//            .baseUrl(BASE_URL)
//            .apiKey(API_KEY)
//            .build();
//    }
//
//    @Bean
//    public StreamingLanguageModel openaiStreamingLanguageModel() {
//        log.info("构建openaiStreamingLanguageModel");
//        return OpenAiStreamingLanguageModel.builder()
//            .modelName(MODEL_NAME)
//            .baseUrl(BASE_URL)
//            .apiKey(API_KEY)
//            .build();
//    }

    /**
     * 启用可观测性
     */
    @Bean
    public ChatModelListener chatModelListener() {
        log.info("构建ChatModelListener");
        return new ChatModelListener() {
            @Override
            public void onRequest(ChatModelRequestContext requestContext) {
                ChatModelListener.super.onRequest(requestContext);
                log.info("onRequest(): {}", requestContext.chatRequest());
            }

            @Override
            public void onResponse(ChatModelResponseContext responseContext) {
                ChatModelListener.super.onResponse(responseContext);
                log.info("onResponse(): {}", responseContext.chatResponse());
            }

            @Override
            public void onError(ChatModelErrorContext errorContext) {
                ChatModelListener.super.onError(errorContext);
                log.info("onError(): {}", errorContext.error().getMessage());
            }
        };
    }

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
            .id("12345")
            .maxMessages(10)
            .chatMemoryStore(new LangchainPersistentChatMemoryStore())
            .build();
    }
}
