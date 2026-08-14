package com.example.springai.embedding;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeBaseService {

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

    public void addKnowledge(String text) {
        List<Document> chunks = textSplitter.split(new Document(text));
        vectorStore.add(chunks);
    }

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
