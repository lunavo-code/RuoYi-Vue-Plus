package org.dromara.ai.langchain.domain;

import lombok.Data;

@Data
public class BaseStreamRes {
    private String msgType;
    private String content;
}
