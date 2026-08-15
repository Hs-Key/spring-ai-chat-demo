package com.example.springai.dto;

/**
 * 结构化输出目标类型：模型返回的 JSON 会被反序列化成该对象。
 * 字段名必须与 system 提示词里约定的 JSON 字段（answer / confidence）一致。
 */
public record StructuredAnswer(String answer, int confidence) {
}
