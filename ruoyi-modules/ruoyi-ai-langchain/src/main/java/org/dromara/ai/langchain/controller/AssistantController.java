package org.dromara.ai.langchain.controller;

import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import org.dromara.ai.langchain.service.AssistantService;
import org.dromara.common.redis.utils.RedisUtils;
import org.redisson.api.RLock;
import org.redisson.api.RateType;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("ai")
@RequiredArgsConstructor
public class AssistantController {
    private final AssistantService assistantService;

    @GetMapping("chat")
    public ResponseEntity<String> chat(@RequestParam("chatId") String chatId, @RequestParam("message") String message) {
        String loginId = StpUtil.getLoginIdAsString();
        if (chatId.isBlank() || chatId.length() > 128 || message.isBlank()) {
            return ResponseEntity.badRequest().body("会话 ID 或消息不合法");
        }
        if (RedisUtils.rateLimiter("ai:chat:rate:" + loginId, RateType.OVERALL, 10, 60, 120) < 0) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("请求过于频繁，请稍后再试");
        }

        String memoryId = loginId + ":" + chatId;
        RLock lock = RedisUtils.getClient().getLock("ai:chat:lock:" + memoryId);
        if (!lock.tryLock()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("当前会话正在生成回复，请稍后再试");
        }
        try {
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(assistantService.chat(memoryId, message));
        } finally {
            try {
                // 只释放代理缓存的记忆对象，会话消息继续保存在 Redis。
                assistantService.evictChatMemory(memoryId);
            } finally {
                lock.unlock();
            }
        }
    }
}
