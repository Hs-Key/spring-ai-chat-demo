package com.example.springai.chat;

import com.example.springai.embedding.KnowledgeBaseService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * RAG（检索增强生成）服务。
 *
 * 核心思路：大模型不知道我们私有/最新的知识，所以先从一个知识库里「检索」出最相关的
 * 片段，把它作为参考资料塞进 Prompt，再让模型基于这些资料回答。这样既不微调模型，
 * 又能让它回答出知识库里的内容。
 *
 * 流程：问题 -> 向量检索 TopK 片段 -> 拼接进 Prompt -> 模型基于资料回答。
 */
@Service
public class RagChatService {

    private final ChatClient chatClient;
    private final KnowledgeBaseService knowledgeBaseService;

    public RagChatService(ChatClient chatClient, KnowledgeBaseService knowledgeBaseService) {
        this.chatClient = chatClient;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    public String ask(String question) {
        // 1. 检索：在向量库里找出与问题最相似的 topK=2 条知识片段
        List<String> searched = knowledgeBaseService.search(question, 2);
        // 没有命中相关资料时直接拒绝回答，避免模型瞎编（幻觉）
        if (searched.isEmpty()) {
            return "未找到相关内容。";
        }

        // 2. 把检索结果编号，方便模型在回答里引用
        String references = IntStream.range(0, searched.size())
                .mapToObj(i -> (i + 1) + ". " + searched.get(i))
                .collect(Collectors.joining("\n"));

        // 3. 把「问题 + 参考资料」一起发给模型，system 提示词约束它只依据资料回答
        return chatClient.prompt()
                .system("根据参考资料回答，资料中没有的内容就回答不知道。")
                .user("问题：" + question + "\n\n参考资料：\n" + references)
                .call()
                .content();
    }
}
