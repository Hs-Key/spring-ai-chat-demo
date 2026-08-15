package com.example.springai.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.List;

public class OrderTools {

    private final List<DishInfo> dishList = new ArrayList<>();

    {
        dishList.add(new DishInfo("宫保鸡丁", 38));
        dishList.add(new DishInfo("麻婆豆腐", 28));
        dishList.add(new DishInfo("鱼香肉丝", 32));
        dishList.add(new DishInfo("红烧肉", 48));
        dishList.add(new DishInfo("清蒸鲈鱼", 68));
        dishList.add(new DishInfo("西红柿炒蛋", 22));
    }

    @Tool(description = "根据关键字查询菜品。")
    public SearchResult searchDishes(@ToolParam(description = "菜品关键词") String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return new SearchResult("关键字不能为空", null);
        }
        List<DishInfo> searchedDishes = dishList.stream()
                .filter(dish -> dish.name.contains(keyword))
                .toList();
        return new SearchResult("查询到" + searchedDishes.size() + "道菜品。", searchedDishes);
    }

    @Tool(description = "下单前必须先调用 searchDishes 确认菜品存在，再调用本工具下单")
    public OrderResult placeOrder(@ToolParam(description = "菜品名称，不能为空。") String dishName
            , @ToolParam(description = "菜品数量，必须大于0") int quantity) {
        if (dishName == null || dishName.isBlank() || !validateDishName(dishName) || quantity < 1) {
            return new OrderResult("下单失败，菜品名不能为空且数量必须大于0。", -1);
        }
        int amount = dishList
                .stream()
                .filter(d -> d.name.equalsIgnoreCase(dishName))
                .mapToInt(d -> d.price * quantity)
                .sum();
        return new OrderResult("下单成功。", amount);

    }

    private boolean validateDishName(String dishName) {
        return dishList.stream().anyMatch(dish -> dish.name.equalsIgnoreCase(dishName));
    }

    public record DishInfo(String name, int price) {
    }

    public record SearchResult(String message, List<DishInfo> dishList) {
    }

    public record OrderResult(String message, int amount) {
    }
}
