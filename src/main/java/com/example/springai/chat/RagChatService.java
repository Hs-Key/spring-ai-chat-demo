package com.example.springai.chat;

import com.example.springai.embedding.KnowledgeBaseService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class RagChatService {

    private final ChatClient chatClient;
    private final KnowledgeBaseService knowledgeBaseService;

    public RagChatService(ChatClient chatClient, KnowledgeBaseService knowledgeBaseService) {
        this.chatClient = chatClient;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    public String ask(String question) {
        List<String> searched = knowledgeBaseService.search(question, 2);
        if (searched.isEmpty()) {
            return "未找到相关内容。";
        }

        String references = IntStream.range(0, searched.size())
                .mapToObj(i -> (i + 1) + ". " + searched.get(i))
                .collect(Collectors.joining("\n"));

        return chatClient.prompt()
                .system("根据参考资料回答，资料中没有的内容就回答不知道。")
                .user("问题：" + question + "\n\n参考资料：\n" + references)
                .call()
                .content();
    }
}
