package com.example.springai.embedding;

import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class KnowledgeBaseServiceTest {

    @Autowired
    KnowledgeBaseService knowledgeBaseService;

    @Autowired
    EmbeddingModel embeddingModel;

    @Test
    void test() {
        List<String> hits = knowledgeBaseService.search("孙少平", 2);
        System.out.println("检索结果：");
        hits.forEach(h -> System.out.println(" - " + h));
    }
}