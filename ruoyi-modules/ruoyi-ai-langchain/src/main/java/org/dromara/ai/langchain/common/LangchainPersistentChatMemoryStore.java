package org.dromara.ai.langchain.common;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.dromara.common.redis.utils.RedisUtils;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class LangchainPersistentChatMemoryStore implements ChatMemoryStore {

    private static final String KEY_PREFIX = "ai:chat:memory:";
    private static final Duration MEMORY_TTL = Duration.ofDays(7);

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        String snapshot = RedisUtils.getCacheObject(KEY_PREFIX + memoryId);
        return snapshot == null ? List.of() : ChatMessageDeserializer.messagesFromJson(snapshot);
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        RedisUtils.setCacheObject(KEY_PREFIX + memoryId, ChatMessageSerializer.messagesToJson(messages), MEMORY_TTL);
    }

    @Override
    public void deleteMessages(Object memoryId) {
        RedisUtils.deleteObject(KEY_PREFIX + memoryId);
    }
}
