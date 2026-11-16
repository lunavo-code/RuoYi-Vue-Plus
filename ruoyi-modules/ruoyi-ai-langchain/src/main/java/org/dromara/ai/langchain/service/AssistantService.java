package org.dromara.ai.langchain.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.spring.AiService;
import org.dromara.ai.langchain.constant.SystemPromptConstant;
import reactor.core.publisher.Flux;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;

@AiService(
    wiringMode = EXPLICIT,
    chatModel = "openAiChatModel",
    streamingChatModel = "openAiStreamingChatModel"
)
public interface AssistantService {

    @SystemMessage(SystemPromptConstant.SYS_PROMPT)
    String chat (String userMessage);

    @SystemMessage(SystemPromptConstant.SYS_PROMPT)
    Flux<String> flux(String userMessage);

    @SystemMessage(SystemPromptConstant.SYS_PROMPT)
    TokenStream stream(String message);

}
