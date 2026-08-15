# Spring AI 聊天演示项目（spring-ai-chat-demo）

一个用来学习 **Spring AI 2.0.0** 的练手项目。它通过一个最小的 REST 应用，串联起 Spring AI
的多个核心能力：ChatClient 对话、结构化输出、流式响应、对话记忆、RAG 检索增强生成，以及
Tool Calling 工具调用。

> 目标是学习，不追求生产级。因此使用内存版向量库、内置示例知识，密钥从环境变量读取。

## 技术栈

- Java 17
- Spring Boot 4.1.x
- Spring AI 2.0.0（`spring-ai-bom` 管理版本）
- Maven
- 对话模型：DeepSeek（`deepseek-chat`）
- 嵌入模型：本地 OpenAI 兼容服务（LM Studio 的 `bge-small`）

## 请求链路

```text
HTTP 请求 -> Controller -> Service -> ChatClient -> 模型 -> 大模型 API
```

## 运行前提

1. **DeepSeek API Key**：设置环境变量 `DEEPSEEK_API_KEY`，不写进代码或 Git。
2. **本地嵌入服务**：RAG 功能依赖本地的 OpenAI 兼容端点（默认 `http://localhost:1234/v1`，
   模型 `bge-small`，例如用 LM Studio 启动）。普通对话不需要它。

```bash
export DEEPSEEK_API_KEY=sk-xxxx
```

## 启动

```bash
mvn spring-boot:run
```

启动时 `KnowledgeDataInitializer` 会把内置的 8 段知识文本写入内存向量库，供 RAG 使用。

## 功能与接口

| 功能 | 方法/路径 | 说明 | 关键类 |
|------|-----------|------|--------|
| 简单问答 | `POST /chat` | 一次性的同步问答 | `ChatService.ask` |
| 结构化输出 | `POST /chat/structured` | 返回 JSON 对象（`answer`/`confidence`） | `ChatService.askForStructuredOutput` |
| 流式响应 | `GET /chat/stream?message=...` | SSE 流式输出（打字机效果） | `ChatService.stream` |
| 对话记忆 | `GET /chat/memory?message=&conversationId=` | 带会话历史的多轮对话 | `ChatService.chatWithMemory` |
| RAG | — | 基于知识库检索后回答 | `RagChatService` |
| 工具调用 | — | 模型主动调用图书/点餐工具 | `ToolCallingDemoService` |

### 示例 curl

```bash
# 简单问答
curl -X POST http://localhost:8080/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"什么是 Spring AI？"}'

# 流式
curl -N "http://localhost:8080/chat/stream?message=讲个冷笑话"

# 多轮记忆（用同一个 conversationId 保持上下文）
curl "http://localhost:8080/chat/memory?message=我叫小明&conversationId=s1"
curl "http://localhost:8080/chat/memory?message=我叫什么&conversationId=s1"
```

## 核心概念与代码位置

### 1. ChatClient —— 调用的门面
`config/AiConfig.java` 定制了一个挂上 `SimpleLoggerAdvisor` 的 `ChatClient` Bean。业务层只依赖
`ChatClient`，用流式 API 组装 Prompt：`.prompt().user(...).call().content()`。

### 2. 结构化输出
`chat/ChatService.java` 通过 system 提示词约束模型输出指定 JSON，再 `.entity(StructuredAnswer.class)`
把 JSON 反序列化成 Java 对象。

### 3. 流式响应
`ChatController.stream` 用 `produces = TEXT_EVENT_STREAM_VALUE` 返回 Reactor 的 `Flux<String>`，
`chat/ChatService.java` 里 `stream().content()` 逐块产出文本。

### 4. 对话记忆
大模型无状态。`MessageChatMemoryAdvisor` 依据 `conversationId` 从 `MessageWindowChatMemory`
（滑动窗口，保留最近 N 轮）取出历史并拼回 Prompt，实现跨轮记忆。

### 5. RAG 检索增强生成
- `embedding/KnowledgeBaseService.java`：文本切块 -> 向量化 -> 存入 `SimpleVectorStore`；查询时按相似度返回 topK 片段。
- `chat/RagChatService.java`：把检索结果编号后拼进 Prompt，提示词约束模型「只依据资料回答」。

### 6. Tool Calling 工具调用
- `tool/LibraryTools.java`、`tool/OrderTools.java`：用 `@Tool` / `@ToolParam` 把普通方法暴露给模型。
- `tool/ToolCallingDemoService.java`：`.tools(new LibraryTools())` 注册工具。
- 工具描述里可约定调用顺序，内部也可做参数校验（参考 `OrderTools.placeOrder`）。

## 配置说明（application.yml）

| 配置 | 作用 |
|------|------|
| `spring.ai.deepseek.*` | 对话模型走 DeepSeek，Key 从 `${DEEPSEEK_API_KEY}` 读取 |
| `spring.ai.openai.*` | 嵌入模型走本地 OpenAI 兼容端点（`bge-small`） |
| `spring.ai.model.chat` | 声明默认聊天模型为 deepseek |
| `logging.level...advisor: debug` | 打印每次调用的 Prompt 与模型输出，便于学习 |

## 测试

```bash
mvn test
```

- `EmbeddingModelDemoTests`、`SpringAiApplicationTests`：验证容器能启动、Embedding 可用。
- `ToolCallingDemoTests`：验证模型能调用 `OrderTools`（需要 DeepSeek Key 与网络）。
- `RagChatServiceTest`、`KnowledgeBaseServiceTest`、`chat/` 下测试：验证检索与 RAG。

> 部分测试会真实调用 DeepSeek / 本地嵌入服务，请先确保环境变量与本地服务就绪。

## 目录结构

```text
src/main/java/com/example/springai
├── SpringAiApplication.java     # 启动入口
├── config/
│   ├── AiConfig.java            # ChatClient / VectorStore Bean 定制
│   └── KnowledgeDataInitializer.java  # 启动时灌入示例知识
├── chat/
│   ├── ChatService.java         # 对话：基础 / 结构化 / 流式 / 记忆
│   └── RagChatService.java      # RAG 问答
├── controller/ChatController.java   # REST 接口
├── dto/                         # 请求 / 响应 / 结构化输出类型
├── embedding/KnowledgeBaseService.java # 向量写入与检索
└── tool/                        # 工具类与 Tool Calling 演示
```
