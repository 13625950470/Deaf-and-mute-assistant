package com.hip.langchain4jdemo.controller;

import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import static dev.langchain4j.model.LambdaStreamingResponseHandler.onPartialResponse;

/**
 * SSE聊天控制器
 */
@RestController
@RequestMapping("/chat")
public class SseChatController {

    @Autowired
    private StreamingChatLanguageModel streamingChatLanguageModel;

    /**
     * ai SSE推送的聊天回复
     */
    @GetMapping(value = "/stream", produces = "text/event-stream;charset=utf-8")
    public Flux<String> chatSse(@RequestParam(defaultValue = "你好，你叫什么名字？") String message) {
        return Flux.create(sink -> {
            streamingChatLanguageModel.chat(message, new StreamingChatResponseHandler() {
                /**
                 * 收到部分ai回复时回调
                 */
                @Override
                public void onPartialResponse(String partialResponse) {
                    System.out.println("onPartialResponse: " + partialResponse);
                    sink.next(partialResponse);
                }
                /**
                 * 收到完整的ai回复时回调
                 */
                @Override
                public void onCompleteResponse(ChatResponse chatResponse) {
                    System.out.println("onCompleteResponse: " + chatResponse);
                    sink.complete();
                }
                /**
                 * 出现错误时回调
                 */
                @Override
                public void onError(Throwable throwable) {
                    throwable.printStackTrace();
                    sink.error(throwable);
                }
            });
        });
    }

    /**
     * ai SSE推送的聊天回复
     * 官方提供的更为更紧凑的流式传输响应方式
     */
    @GetMapping(value = "/stream/partial", produces = "text/event-stream;charset=utf-8")
    public Flux<String> chatSsePartial(@RequestParam(defaultValue = "你好，你叫什么名字？") String message) {
        return Flux.create(sink -> {
            streamingChatLanguageModel.chat(message, onPartialResponse(sink::next));
        });
    }
}