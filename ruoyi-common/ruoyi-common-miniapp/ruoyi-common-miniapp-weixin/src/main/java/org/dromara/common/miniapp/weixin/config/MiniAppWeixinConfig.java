package org.dromara.common.miniapp.weixin.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class MiniAppWeixinConfig {
    @PostConstruct
    public void init() {
        log.info("加载wxJava配置");
    }
}
