package com.example.springai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 自定义 AI 相关 Bean 的配置类。
 *
 * Spring AI 的 Starter 已经自动配置了 ChatClient.Builder、EmbeddingModel、VectorStore.Builder
 * 等基础 Bean，这里只对它们做「二次定制」，并注册成可以直接注入业务代码的 Bean。
 */
@Configuration
public class AiConfig {

    /**
     * 定制一个 ChatClient Bean。
     * ChatClient 是 Spring AI 对「模型调用」的门面（facade），业务层只依赖它，不关心底层是
     * DeepSeek 还是 OpenAI。
     *
     * defaultAdvisors：给每一次调用挂上 Advisor（顾问），类似拦截器。
     * SimpleLoggerAdvisor 会在每次对话时把「发出去的 Prompt」和「模型返回的结果」打印到日志，
     * 方便学习时观察完整输入输出。application.yml 中开启了该包的 debug 日志。
     */
    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.defaultAdvisors(new SimpleLoggerAdvisor()).build();
    }

    /**
     * 定制一个内存版向量数据库 Bean（SimpleVectorStore）。
     * 向量数据库用来做 RAG（检索增强生成）：把知识文本切成块 -> 转成向量 -> 存入这里；
     * 查询时用「问题的向量」做相似度检索，找出最相关的知识片段。
     *
     * SimpleVectorStore 存在内存里，重启即丢失，仅用于学习演示。
     * EmbeddingModel 由 application.yml 中的 openai(本地 bge-small) 自动配置。
     */
    @Bean
    VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
