package com.example.springai.controller;

import com.example.springai.chat.ChatService;
import com.example.springai.dto.ChatRequest;
import com.example.springai.dto.ChatResponse;
import com.example.springai.dto.StructuredAnswer;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest chatRequest) {
        return new ChatResponse(chatService.ask(chatRequest.message()));
    }

    @PostMapping("/structured")
    public StructuredAnswer chatForStructuredOutput(@RequestBody ChatRequest chatRequest) {
        return chatService.askForStructuredOutput(chatRequest.message());
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message) {
        return chatService.stream(message);
    }

    @GetMapping("/memory")
    public ChatResponse chatWithMemory(@RequestParam("message") String message,
                                       @RequestParam("conversationId") String conversationId) {
        return chatService.chatWithMemory(message, conversationId);
    }
}
