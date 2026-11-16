package org.dromara.ai.langchain.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.dromara.ai.langchain.annotations.ToolMeta;
import org.springframework.stereotype.Component;

@Component
public class PlusTool implements BaseTool {
    @Tool(
        name = "计算加减",
        value = "计算数值a加数值b减数值c的结果",
        metadata = """
            {"a": "b", "c": "d"}
            """
    )
    public int addAndSub(
        @P("数值a") int a,
        @P("数值b") int b,
        @P("数值c") int c
    ) {
        return a + b - c;
    }
}
