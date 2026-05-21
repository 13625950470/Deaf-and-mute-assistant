package com.hip.langchain4jdemo.controller;


import com.hip.langchain4jdemo.config.ModelConfig;
import com.hip.langchain4jdemo.config.MqttProviderConfig;
import dev.langchain4j.service.TokenStream;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;

import java.util.concurrent.CompletableFuture;

/**
 * 拥有记忆的聊天控制器
 */
@RestController
@RequestMapping("/chat")
@Tag(name = "用户管理", description = "提供用户的增删改查操作")
public class AssistantChatController {
    @Autowired
    private ModelConfig.Assistant assistant;
    @Autowired
    private MqttProviderConfig providerClient;
    /**
     * 拥有记忆的ai回复
     * @param message
     * @return
     */
    @GetMapping(value = "/assistant", produces = "text/plain;charset=UTF-8")
    public String assistant(@RequestParam int userId, @RequestParam(defaultValue = "你好，你叫什么名字？") String message) {
        return assistant.chat(userId, message);
    }

    /**
     * 拥有记忆的ai SSE推送的聊天回复
     * @param message
     * @return
     */
    @GetMapping(value = "/stream/assistant", produces = "text/event-stream;charset=utf-8")
    public Flux<String> streamAssistant(
            HttpServletResponse response,
            @RequestParam int userId,
            @RequestParam(defaultValue = "你好") String message) {

        // 设置编码和响应头（Servlet 方式）
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/event-stream;charset=utf-8");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Connection", "keep-alive");

        return Flux.create(sink -> {
            TokenStream stream = assistant.stream(userId, message.trim());

            stream.onPartialResponse(s -> {
                        if (!s.isEmpty()) {
                            System.out.println("data: " + s);
                            sink.next("data: " + s + "\n\n");
                        }
                    })
                    .onCompleteResponse(r -> sink.complete())
                    .onError(sink::error);

            CompletableFuture.runAsync(stream::start)
                    .exceptionally(ex -> {
                        sink.error(ex);
                        return null;
                    });

        }, FluxSink.OverflowStrategy.BUFFER);
    }
    /**
     * 拥有角色记忆的ai回复
     * @param message
     * @return
     */
    @GetMapping("/roleAssistant")
    public String assistant(@RequestParam int userId, @RequestParam(defaultValue = "你好，你叫什么名字？") String message,@RequestParam String currentData) {
        return assistant.chat(userId, message,currentData);
    }
}