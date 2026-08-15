package com.example.springai.tool;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrderToolsTest {

    @Autowired
    ChatClient chatClient;

    @Test
    void testToolCalling() {
        String result = chatClient.prompt()
                .tools(new OrderTools())
                .user("帮我点 2 份宫保鸡丁")
                .call()
                .content();
        System.out.println(result);
    }
}