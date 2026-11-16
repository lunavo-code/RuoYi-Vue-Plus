package org.dromara.ai.langchain.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.memory.ChatMemoryAccess;
import org.dromara.ai.langchain.constant.SystemPromptConstant;
import reactor.core.publisher.Flux;

public interface AssistantService extends ChatMemoryAccess {

    @SystemMessage(SystemPromptConstant.SYS_PROMPT)
    String chat(@MemoryId String memoryId, @UserMessage String userMessage);

    @SystemMessage(SystemPromptConstant.SYS_PROMPT)
    Flux<String> flux(@MemoryId String memoryId, @UserMessage String userMessage);

    @SystemMessage(SystemPromptConstant.SYS_PROMPT)
    TokenStream stream(@MemoryId String memoryId, @UserMessage String message);

}
