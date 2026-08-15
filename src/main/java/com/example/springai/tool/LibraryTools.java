package com.example.springai.tool;

import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class LibraryTools {

    private static final Map<String, Integer> STOCK = Map.of(
            "平凡的世界", 3,
            "呐喊", 0,
            "红楼梦", 12);

    @Tool(description = "查询指定图书的实时库存数量，返回剩余本数，0 表示缺货")
    public int getStock(@ToolParam(description = "图书名称") String bookName) {
        return STOCK.getOrDefault(bookName, -1);
    }
}
