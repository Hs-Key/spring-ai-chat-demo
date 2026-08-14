# Spring AI 聊天示例设计

## 目标

构建一个最小 REST 应用，验证完整的 Spring AI 调用链：

```text
HTTP 请求 -> ChatController -> ChatService -> ChatClient
-> DeepSeekChatModel -> DeepSeek API
```

这个项目主要用于学习 Spring AI，不追求一次做成生产级聊天平台。

## 技术栈

- Java 17
- Spring Boot 4.1.x
- Spring AI 2.0.0
- Maven
- `spring-boot-starter-web`
- `spring-ai-starter-model-deepseek`

DeepSeek API Key 从环境变量 `DEEPSEEK_API_KEY` 读取，不把密钥写入代码或提交到 Git。

## 组件

### `ChatController`

提供 `POST /chat` 接口，接收包含 `message` 的请求对象，调用 `ChatService`，返回包含
`answer` 的响应对象。

### `ChatService`

负责应用层的 AI 调用。它注入 `ChatClient` 并构造简单的用户 Prompt，不接触 DeepSeek
的 HTTP 协议或厂商 SDK 类型。

### `ChatClient`

由 Spring AI 自动配置的 `ChatClient.Builder` 创建，是业务代码使用的门面，负责 Prompt
构建和响应提取。

## API

```text
POST /chat
Content-Type: application/json

{"message":"什么是 Spring AI？"}
```

成功响应：

```json
{"answer":"..."}
```

## 互动学习方式

每个知识点按以下顺序进行：

1. 先说明目标和关键概念。
2. 助手演示一段最小代码，并解释代码为什么这样写。
3. 学习者独立完成一个相近但不完全相同的小题。
4. 助手只提供必要提示，不直接替学习者完成作业。
5. 学习者运行代码，助手根据错误和结果继续讲解。

学习者负责主要业务代码；助手负责搭建必要的项目骨架、讲解 Spring AI 机制、检查实现
和帮助定位问题。

## 错误处理

第一阶段使用 Spring Boot 默认错误处理，不自定义错误响应和重试策略。默认错误响应不
包含 API Key。生产化阶段再学习厂商错误映射、超时、重试和降级。

## 验证方式

- 使用 Maven 编译项目。
- 在不硬编码密钥的前提下启动应用。
- 设置 `DEEPSEEK_API_KEY` 后使用 `curl` 调用 `POST /chat`。
- 添加一个验证 Spring 容器能够启动的测试。

## 第一阶段不做

- 数据库和对话记忆
- RAG 和向量数据库
- Tool Calling 和 MCP
- 用户认证
- 自定义重试配置
- 流式响应和 SSE

同步调用链理解清楚后，再单独增加流式响应作为下一阶段练习。
