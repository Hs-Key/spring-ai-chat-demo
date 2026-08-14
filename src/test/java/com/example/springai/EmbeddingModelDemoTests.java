package com.example.springai;

import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EmbeddingModelDemoTests {

    @Autowired
    EmbeddingModel embeddingModel;

    @Test
    void demo() {
        float[] a = embeddingModel.embed("我的手机坏了，想修一下");
        float[] b = embeddingModel.embed("手机屏幕碎了需要维修");
        float[] c = embeddingModel.embed("今天天气很好");

        System.out.println("向量维度: " + a.length);
        System.out.println("相似度(修手机 vs 修手机): " + cosine(a, b));
        System.out.println("相似度(修手机 vs 天气):   " + cosine(a, c));
    }

    static float cosine(float[] a, float[] b) {
        float dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return (float) (dot / (Math.sqrt(na) * Math.sqrt(nb)));
    }
}
