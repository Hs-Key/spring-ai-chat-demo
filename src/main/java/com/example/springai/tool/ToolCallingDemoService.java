package com.example.springai.tool;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Tool Calling（工具调用）演示服务。
 *
 * 让大模型能够「调用外部工具」。把 @Tool 注解的方法注册给模型后，模型在需要时会主动
 * 发起一次工具调用（如查库存、下单），拿到结果后再组织语言回答用户。
 *
 * 流程：用户问题 -> 模型决定调用某个工具 -> 执行工具拿到结果 -> 结果回传给模型 -> 模型总结回答
 */
@Service
public class ToolCallingDemoService {

    private final ChatClient chatClient;

    public ToolCallingDemoService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 带工具能力的问答。
     * .tools(new LibraryTools()) 把 LibraryTools 里所有 @Tool 方法注册给模型，
     * 模型回答时需要实时数据（如库存）就会去调用它们。
     */
    public String ask(String question) {
        return chatClient.prompt()
                .tools(new LibraryTools())
                .user(question)
                .call()
                .content();
    }
}
