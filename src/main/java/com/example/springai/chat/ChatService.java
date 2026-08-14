package com.example.springai.chat;

import com.example.springai.dto.ChatResponse;
import com.example.springai.dto.StructuredAnswer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class ChatService {

    private final ChatClient chatClient;

    private final ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String ask(String msg) {
        return chatClient.prompt()
                .user(msg)
                .call()
                .content();
    }

    public StructuredAnswer askForStructuredOutput(String message) {
        return
                chatClient
                        .prompt()
                        .system("返回JSON，字段名称必须是 answer 和 confidence，confidence范围0～100。不要输出Markdown。")
                        .user(message)
                        .call()
                        .entity(StructuredAnswer.class);
    }

    public Flux<String> stream(String message) {
        return chatClient
                .prompt()
                .user(message)
                .stream()
                .content();
    }

    public ChatResponse chatWithMemory(String message, String conversationId) {
        return new ChatResponse(
            chatClient.prompt()
                    .user(message)
                    .advisors( advisorSpec -> advisorSpec
                            .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                            .param(ChatMemory.CONVERSATION_ID, conversationId))
                    .call()
                    .content()
        );
    }
}
