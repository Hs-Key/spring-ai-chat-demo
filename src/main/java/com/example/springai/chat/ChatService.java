package com.example.springai.chat;

import com.example.springai.dto.ChatResponse;
import com.example.springai.dto.StructuredAnswer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 聊天核心服务：演示 Spring AI ChatClient 的几种常用调用方式。
 *
 * ChatClient 采用「流式 API」风格：builder 先声明 user/system 消息，
 * 再以 call()（同步）或 stream()（流式）终结，最后用 content()/entity() 取结果。
 */
@Service
public class ChatService {

    private final ChatClient chatClient;

    /**
     * 对话记忆存储。MessageWindowChatMemory 是「滑动窗口」式记忆：
     * 只保留最近 N 轮消息（默认约 100 个 token），超出会被丢弃。
     */
    private final ChatMemory chatMemory = MessageWindowChatMemory.builder().build();

    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /** 最简单的一次性问答：发送一条用户消息，同步等待完整回答。 */
    public String ask(String msg) {
        return chatClient.prompt()
                .user(msg)
                .call()      // 同步调用，阻塞直到拿到完整响应
                .content();  // 取出模型回复的纯文本
    }

    /**
     * 结构化输出：让模型直接返回一个 Java 对象，而不是字符串。
     * 原理：system 提示词约束模型输出 JSON，Spring AI 内部用 Jackson 把 JSON
     * 反序列化成传入的 .entity(Class) 对应的对象。
     */
    public StructuredAnswer askForStructuredOutput(String message) {
        return
                chatClient
                        .prompt()
                        // 通过 system 消息约束输出格式：只返回 JSON 且字段固定
                        .system("返回JSON，字段名称必须是 answer 和 confidence，confidence范围0～100。不要输出Markdown。")
                        .user(message)
                        .call()
                        .entity(StructuredAnswer.class); // 把模型返回的 JSON 映射成 StructuredAnswer
    }

    /**
     * 流式响应：用 stream() 代替 call()，返回 Reactor 的 Flux<String>，
     * 模型是边生成边吐出文本的。HTTP 层再配 SSE 推给前端，实现打字机效果。
     */
    public Flux<String> stream(String message) {
        return chatClient
                .prompt()
                .user(message)
                .stream()   // 异步流式
                .content(); // 逐块输出文本
    }

    /**
     * 带记忆的多轮对话。
     * 大模型本身是无状态的（不记得之前的对话），要靠 Advisor 把历史消息拼回去。
     * MessageChatMemoryAdvisor 会根据 conversationId 把该会话的历史消息自动注入 Prompt。
     * 不同的 conversationId 代表不同的用户会话，记忆相互隔离。
     */
    public ChatResponse chatWithMemory(String message, String conversationId) {
        return new ChatResponse(
            chatClient.prompt()
                    .user(message)
                    .advisors(advisorSpec -> advisorSpec
                            // 挂上记忆顾问，让它管理历史消息的存取
                            .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                            // 告诉记忆顾问当前属于哪个会话
                            .param(ChatMemory.CONVERSATION_ID, conversationId))
                    .call()
                    .content()
        );
    }
}
