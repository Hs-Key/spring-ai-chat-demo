package com.example.springai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.springai.tool.ToolCallingDemoService;

@SpringBootTest
class ToolCallingDemoTests {

    @Autowired
    ToolCallingDemoService service;

    @Test
    void demo() {
        System.out.println("Q: 平凡的世界有库存吗？");
        System.out.println("A: " + service.ask("平凡的世界有库存吗？"));
        System.out.println();
        System.out.println("Q: 呐喊还有货吗？");
        System.out.println("A: " + service.ask("呐喊还有货吗？"));
    }
}
