# Spring AI 聊天示例实施计划

> **给执行者：** 按任务逐项执行。涉及学习者代码时必须暂停，让学习者先完成，不要直接代写。

**目标：** 构建一个 Java 17、Spring Boot 4.1.x、Spring AI 2.0.0 的 DeepSeek REST 聊天示例。

**架构：** 使用 `ChatController -> ChatService -> ChatClient` 的分层结构。DeepSeek Starter
自动创建 `DeepSeekChatModel`，业务代码只依赖 Spring AI 的 `ChatClient`。

**技术栈：** Java 17、Maven、Spring Boot 4.1.0、Spring AI 2.0.0、Spring Web、DeepSeek。

---

## 文件清单

- 创建：`pom.xml`，Maven 依赖和版本管理
- 创建：`.gitignore`，忽略构建产物和本地配置
- 创建：`src/main/java/com/example/springai/SpringAiApplication.java`，应用入口
- 创建：`src/main/java/com/example/springai/config/AiConfig.java`，创建 `ChatClient` Bean
- 创建：`src/main/resources/application.yml`，DeepSeek 配置
- 创建：`src/test/java/com/example/springai/SpringAiApplicationTests.java`，容器启动测试
- 学习者创建：`src/main/java/com/example/springai/chat/ChatService.java`
- 学习者创建：`src/main/java/com/example/springai/chat/ChatController.java`

## Task 1: 搭建 Maven 骨架

**执行者：助手**

- [ ] 创建 `pom.xml`，内容如下：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>spring-ai-chat-demo</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>spring-ai-chat-demo</name>
    <description>Interactive Spring AI learning project</description>

    <properties>
        <java.version>17</java.version>
        <spring-ai.version>2.0.0</spring-ai.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.ai</groupId>
                <artifactId>spring-ai-bom</artifactId>
                <version>${spring-ai.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-starter-model-deepseek</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] 创建 `.gitignore`：

```gitignore
target/
.idea/
*.iml
.DS_Store
.env
```

- [ ] 创建 `SpringAiApplication.java`：

```java
package com.example.springai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiApplication.class, args);
    }
}
```

- [ ] 创建 `application.yml`：

```yaml
spring:
  ai:
    deepseek:
      api-key: ${DEEPSEEK_API_KEY}
      chat:
        model: deepseek-chat
```

- [ ] 运行 `mvn -q -DskipTests compile`，确认依赖和 Java 版本可用。

## Task 2: 创建 ChatClient Bean

**执行者：助手**

- [ ] 创建 `AiConfig.java`：

```java
package com.example.springai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
```

- [ ] 解释 `ChatClient.Builder` 为什么可以被 Spring 注入，以及 DeepSeek `ChatModel` 在哪一步被自动配置。

## Task 3: 验证 Spring 容器启动

**执行者：助手**

- [ ] 创建 `SpringAiApplicationTests.java`：

```java
package com.example.springai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.ai.deepseek.api-key=test-key")
class SpringAiApplicationTests {

    @Test
    void contextLoads() {
    }
}
```

- [ ] 运行 `mvn -q test`，预期测试通过，且不会访问 DeepSeek API。

## Task 4: 学习者实现 ChatService

**执行者：学习者**

在看到完整答案前，创建 `ChatService.java`，满足以下契约：

- 类使用 `@Service`。
- 构造方法注入 `ChatClient`。
- 提供 `String ask(String message)` 方法。
- 使用 `chatClient.prompt().user(message).call().content()`。
- 不导入 `DeepSeekChatModel`、`DeepSeekApi` 或其他厂商类型。

完成后先运行 `mvn -q test`，再把文件内容和编译结果发给助手检查。

## Task 5: 学习者实现 ChatController

**执行者：学习者**

创建 `ChatController.java`，满足以下契约：

- 类使用 `@RestController`。
- 类级别路径为 `/chat`。
- 提供 `POST /chat` 方法。
- 使用 Java `record` 表示请求和响应：`ChatRequest(String message)`、`ChatResponse(String answer)`。
- Controller 只调用 `ChatService`，不直接调用 `ChatClient`。
- 请求体使用 `@RequestBody`。

完成后运行 `mvn -q test`，再由助手演示如何设置环境变量和调用接口。

## Task 6: 运行端到端验证

**执行者：学习者**

- [ ] 设置当前 Shell 的密钥：

```bash
export DEEPSEEK_API_KEY='你的真实密钥'
```

- [ ] 启动应用：

```bash
mvn spring-boot:run
```

- [ ] 另开终端调用：

```bash
curl -X POST http://localhost:8080/chat \
  -H 'Content-Type: application/json' \
  -d '{"message":"用一句话解释 Spring AI"}'
```

- [ ] 检查返回 JSON 中存在非空的 `answer` 字段。
- [ ] 由学习者解释请求从 Controller 到 DeepSeek API 的完整路径。

## Task 7: 第一阶段复盘题

**执行者：学习者**

不查资料回答：

1. 为什么 `ChatService` 不应该依赖 `DeepSeekChatModel`？
2. `call()` 和 `content()` 各自负责什么？
3. 如果换成另一个 Spring AI 模型 Starter，哪些代码理论上不需要改？
4. 为什么 API Key 放环境变量，而不是 `application.yml` 明文？

助手根据回答决定是否进入结构化输出和流式响应阶段。
