//package com.hip.langchain4jdemo.controller;
//
//import dev.langchain4j.model.chat.request.ChatRequest;
//import dev.langchain4j.model.chat.request.ResponseFormat;
//import dev.langchain4j.model.chat.request.ResponseFormatType;
//import dev.langchain4j.model.chat.request.json.JsonArraySchema;
//import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
//import dev.langchain4j.model.chat.request.json.JsonSchema;
//import dev.langchain4j.model.chat.request.json.JsonStringSchema;
//import dev.langchain4j.model.ollama.OllamaChatModel;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import static dev.langchain4j.data.message.UserMessage.userMessage;
//
///**
// * 普通聊天控制器
// */
//@RestController
//@RequestMapping("/chat")
//public class ChatController {
//    @Autowired
//    private OllamaChatModel ollamaChatModel;
//
//    /**
//     * 普通的聊天回复
//     * @return
//     */
//    @GetMapping
//    public String chat(@RequestParam(defaultValue = "你好，你叫什么名字？") String message) {
//        return ollamaChatModel.chat(message);
//    }
//
//    /**
//     * 指定放回json格式的聊天回复
//     * @return
//     */
//    @GetMapping("/typedChat")
//    public String typedChat(@RequestParam(defaultValue = "你好，你叫什么名字？") String message) {
//        return ollamaChatModel.chat(ChatRequest.builder()
//                .messages(userMessage(message))
//                .responseFormat(ResponseFormat.builder()
//                        .type(ResponseFormatType.JSON)
//                        //json格式的schema
//                        .jsonSchema(JsonSchema.builder().rootElement(JsonObjectSchema.builder()
//                                        .addProperty("name", JsonStringSchema.builder().build())
//                                        .addProperty("capital", JsonStringSchema.builder().build())
//                                        .addProperty(
//                                                "introduce",
//                                                JsonArraySchema.builder()
//                                                        .items(JsonStringSchema.builder().build())
//                                                        .build())
//                                        .required("name", "capital", "introduce")//要求必须有name,capital,introduce三个属性
//                                        .build())
//                                .build())
//                        .build())
//                .build()).aiMessage().text();
//    }
//}