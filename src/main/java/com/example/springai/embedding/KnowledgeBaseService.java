package com.example.springai.embedding;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 知识库服务：负责把文本写入向量库，以及按语义相似度检索。
 *
 * 向量检索流程：
 *   写入：原文 -> 切块 -> 每块转成向量(Embedding) -> 存入 VectorStore
 *   查询：问题 -> 转成向量 -> 与库中所有向量算余弦相似度 -> 返回最相似的 topK 条
 *
 * 底层 Embedding 用的是 application.yml 里配置的本地 OpenAI 兼容服务（bge-small 模型），
 * 因此不需要调用付费的大模型接口，适合本地学习。
 */
@Service
public class KnowledgeBaseService {

    /**
     * 文本切分器：把长文本按 token 数量切成分块，便于向量化与检索。
     * - withChunkSize(300)：每块约 300 个 token
     * - withMinChunkSizeChars(200)：块至少保留 200 个字符
     * - withPunctuationMarks：优先在句号/问号/叹号/分号等标点处切分，避免把一句话切开
     */
    private final TokenTextSplitter textSplitter = TokenTextSplitter
            .builder()
            .withChunkSize(300)
            .withMinChunkSizeChars(200)
            .withPunctuationMarks(List.of('。', '？', '！', '；'))
            .build();
    private final VectorStore vectorStore;

    public KnowledgeBaseService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /** 把一段知识文本写入向量库：先切块，再整体向量化并入库。 */
    public void addKnowledge(String text) {
        List<Document> chunks = textSplitter.split(new Document(text));
        vectorStore.add(chunks);
    }

    /**
     * 语义检索：返回与 query 最相似的 topK 条知识片段（纯文本）。
     * - topK：最多返回几条
     * - similarityThreshold(0.5)：相似度低于 0.5 的视为不相关，直接过滤
     */
    public List<String> search(String query, int topK) {
        return vectorStore.similaritySearch(SearchRequest
                        .builder()
                        .query(query)
                        .topK(topK)
                        .similarityThreshold(0.5)
                        .build())
                .stream().map(Document::getText)
                .toList();
    }


}
