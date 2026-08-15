package com.example.springai.dto;

/** 聊天请求体：HTTP JSON 请求反序列化目标，只含用户消息。 */
public record ChatRequest(String message) {
}
