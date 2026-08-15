package com.example.springai.dto;

/** 聊天响应体：HTTP 响应序列化目标，包一层模型的回答。 */
public record ChatResponse(String answer) {
}
