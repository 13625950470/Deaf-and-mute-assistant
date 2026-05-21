package com.hip.langchain4jdemo.config;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import java.util.List;

public class PersistentChatMemoryStore implements ChatMemoryStore {
    /**
     * 获取指定用户的聊天记录
     */
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        return List.of();
    }

    /**
     * 保存聊天记录
     */
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> list) {

    }

    /**
     * 删除指定用户的聊天记录
     */
    @Override
    public void deleteMessages(Object memoryId) {

    }
}