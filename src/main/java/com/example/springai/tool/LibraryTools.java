package com.example.springai.tool;

import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 图书工具类：演示如何把一个普通 Java 方法暴露成可供大模型调用的「工具」。
 *
 * 用 @Tool 注解的方法 + @ToolParam 注解的参数，Spring AI 会自动把它们描述成
 * OpenAI 风格的 function calling schema 发给模型。模型根据描述决定是否调用、
 * 传什么参数。
 */
public class LibraryTools {

    /** 模拟的图书库存表：书名 -> 剩余本数，0 表示缺货。 */
    private static final Map<String, Integer> STOCK = Map.of(
            "平凡的世界", 3,
            "呐喊", 0,
            "红楼梦", 12);

    /**
     * @Tool：标记这是一个可被模型调用的工具。
     *   description 会作为工具的说明发给模型，帮助它判断何时该用这个工具。
     * @ToolParam：标记方法参数，description 告诉模型该传什么。
     */
    @Tool(description = "查询指定图书的实时库存数量，返回剩余本数，0 表示缺货")
    public int getStock(@ToolParam(description = "图书名称") String bookName) {
        // 查不到的书返回 -1 表示「未知」
        return STOCK.getOrDefault(bookName, -1);
    }
}
