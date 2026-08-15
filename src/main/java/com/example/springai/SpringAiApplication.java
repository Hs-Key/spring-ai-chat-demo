package com.example.springai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 应用启动入口。
 *
 * @SpringBootApplication 是三个注解的组合：
 *   1. @EnableAutoConfiguration —— 根据 classpath 依赖自动装配（如启动内置 Tomcat、读取 application.yml）。
 *   2. @ComponentScan          —— 扫描当前包及其子包下的 @Component/@Service/@Controller 等 Bean。
 *   3. @Configuration          —— 标记这是一个配置类。
 *
 * 启动时 Spring 容器会创建 ChatClient、DeepSeek/OpenAI 模型、VectorStore 等 Bean，
 * 并用它们完成一次完整的请求链路：
 *   HTTP -> Controller -> Service -> ChatClient -> 模型 -> 大模型 API
 */
@SpringBootApplication
public class SpringAiApplication {

    public static void main(String[] args) {
        // 启动内嵌 Tomcat 并初始化整个 Spring 容器
        SpringApplication.run(SpringAiApplication.class, args);
    }
}
