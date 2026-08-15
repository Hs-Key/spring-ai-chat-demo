package com.example.springai.controller;

import com.example.springai.chat.ChatService;
import com.example.springai.dto.ChatRequest;
import com.example.springai.dto.ChatResponse;
import com.example.springai.dto.StructuredAnswer;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * REST 控制器：暴露 /chat 相关接口，接收 HTTP 请求并返回响应。
 * Controller 只做「参数转发 + 结果返回」，真正的业务逻辑都在 Service 层。
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    // 构造器注入：Spring 自动把 ChatService Bean 传进来
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /** POST /chat ：最简单的一次性问答，请求体 JSON 里的 message 是用户问题。 */
    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest chatRequest) {
        return new ChatResponse(chatService.ask(chatRequest.message()));
    }

    /** POST /chat/structured ：返回结构化对象（含 answer 和 confidence 两个字段）。 */
    @PostMapping("/structured")
    public StructuredAnswer chatForStructuredOutput(@RequestBody ChatRequest chatRequest) {
        return chatService.askForStructuredOutput(chatRequest.message());
    }

    /**
     * GET /chat/stream ：SSE 流式输出。
     * produces = TEXT_EVENT_STREAM_VALUE 告诉客户端响应是 Server-Sent Events，
     * 前端可逐条收到模型生成的文本块。
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message) {
        return chatService.stream(message);
    }

    /** GET /chat/memory ：带会话记忆的多轮对话，conversationId 区分不同用户会话。 */
    @GetMapping("/memory")
    public ChatResponse chatWithMemory(@RequestParam("message") String message,
                                       @RequestParam("conversationId") String conversationId) {
        return chatService.chatWithMemory(message, conversationId);
    }
}
