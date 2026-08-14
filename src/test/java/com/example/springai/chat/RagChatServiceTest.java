package com.example.springai.chat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class RagChatServiceTest {

    @Autowired
    RagChatService ragChatService;

    @Test
    void testRagChat() {
        System.out.println(ragChatService.ask("孙少平是哪部作品的主角"));
        System.out.println(ragChatService.ask("平凡的世界主角是谁？"));
        System.out.println(ragChatService.ask("相对论是谁提出的？"));
    }
}