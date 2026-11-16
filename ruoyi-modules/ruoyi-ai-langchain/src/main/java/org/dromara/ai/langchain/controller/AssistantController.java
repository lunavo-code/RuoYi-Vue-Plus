package org.dromara.ai.langchain.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.PartialThinking;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.TokenStream;
import dev.langchain4j.service.tool.ToolExecution;
import dev.langchain4j.service.tool.ToolExecutor;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.dromara.ai.langchain.service.AssistantService;
import org.dromara.ai.langchain.tools.BaseTool;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("ai")
@RequiredArgsConstructor
@SaIgnore
public class AssistantController {
    private final AssistantService service;
    private final ChatModel chatModel;
    private final List<BaseTool> toolList;

    @PostConstruct
    public void init() {
        System.out.println(toolList.size());
        toolList.forEach(t -> {
            System.out.println(t.toString());
        });
    }

    @GetMapping("chat")
    public String chat(String message) {
//
//        ToolSpecification toolSpecification = ToolSpecification.builder().build();
//        ToolExecutor toolExecutor = (toolExecutionRequest, memoryId) -> {
//            Map<String, Object> arguments = fromJson(toolExecutionRequest.arguments());
//            String bookingNumber = arguments.get("bookingNumber").toString();
//            Booking booking = getBooking(bookingNumber);
//            return booking.toString();
//        };
//
//        AssistantService build = AiServices.builder(AssistantService.class)
//            .chatModel(chatModel)
//            .tools(Map.of(toolSpecification, toolExecutor))
//            .build();
//        return build.chat(message);
        return service.chat(message);
    }

    @GetMapping("flux")
    public Flux<String> flux(String message) {
        return service.flux(message);
    }

    @GetMapping("stream")
    public void stream(String message) {
        TokenStream tokenStream = service.stream(message);
        tokenStream
            .onPartialResponse((String partialResponse) -> System.out.println(partialResponse))
            .onPartialThinking((PartialThinking partialThinking) -> System.out.println(partialThinking))
//            .onRetrieved((List<Content> contents) -> System.out.println(contents))
            .onIntermediateResponse((ChatResponse intermediateResponse) -> System.out.println(intermediateResponse))
            // 这将在工具执行之前调用。BeforeToolExecution 包含 ToolExecutionRequest（例如工具名称、工具参数等）
//            .beforeToolExecution((Consumer<BeforeToolExecution> beforeToolExecution) -> System.out.println(beforeToolExecution))
            // 这将在工具执行之后调用。ToolExecution 包含 ToolExecutionRequest 和工具执行结果。
            .onToolExecuted((ToolExecution toolExecution) -> System.out.println(toolExecution))
            .onCompleteResponse((ChatResponse response) -> System.out.println(response))
            .onError((Throwable error) -> error.printStackTrace())
            .start();
    }
}
