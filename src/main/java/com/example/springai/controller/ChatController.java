package com.example.springai.controller;

import com.example.springai.chat.ChatService;
import com.example.springai.dto.ChatRequest;
import com.example.springai.dto.ChatResponse;
import com.example.springai.dto.StructuredAnswer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
