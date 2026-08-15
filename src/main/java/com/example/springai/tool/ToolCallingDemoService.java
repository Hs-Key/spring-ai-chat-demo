package com.example.springai.tool;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ToolCallingDemoService {

    private final ChatClient chatClient;

    public ToolCallingDemoService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String ask(String question) {
        return chatClient.prompt()
                .tools(new LibraryTools())
                .user(question)
                .call()
                .content();
    }
}
