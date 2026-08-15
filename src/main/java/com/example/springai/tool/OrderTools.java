package com.example.springai.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.List;

/**
 * 点餐工具类：演示更复杂的多工具 Tool Calling。
 * 展示了如何在工具内部做参数校验，以及如何用工具描述约束调用顺序
 * （先 searchDishes 确认菜品，再 placeOrder 下单）。
 */
public class OrderTools {

    /** 模拟的菜品菜单：菜名 -> 单价（元）。 */
    private final List<DishInfo> dishList = new ArrayList<>();

    // 实例初始化块：构造前先把菜单数据准备好
    {
        dishList.add(new DishInfo("宫保鸡丁", 38));
        dishList.add(new DishInfo("麻婆豆腐", 28));
        dishList.add(new DishInfo("鱼香肉丝", 32));
        dishList.add(new DishInfo("红烧肉", 48));
        dishList.add(new DishInfo("清蒸鲈鱼", 68));
        dishList.add(new DishInfo("西红柿炒蛋", 22));
    }

    /** 根据关键词模糊搜索菜品，返回匹配的菜品列表。 */
    @Tool(description = "根据关键字查询菜品。")
    public SearchResult searchDishes(@ToolParam(description = "菜品关键词") String keyword) {
        // 参数校验：关键词为空时给出友好提示
        if (keyword == null || keyword.isBlank()) {
            return new SearchResult("关键字不能为空", null);
        }
        // 用 contains 做简单的模糊匹配
        List<DishInfo> searchedDishes = dishList.stream()
                .filter(dish -> dish.name.contains(keyword))
                .toList();
        return new SearchResult("查询到" + searchedDishes.size() + "道菜品。", searchedDishes);
    }

    /**
     * 下单工具。
     * description 里写明「下单前必须先调用 searchDishes 确认菜品存在」，
     * 这样模型会遵循正确的调用顺序。
     * 内部也做了双重校验：菜名合法 + 数量大于 0，防止模型乱传参数。
     */
    @Tool(description = "下单前必须先调用 searchDishes 确认菜品存在，再调用本工具下单")
    public OrderResult placeOrder(@ToolParam(description = "菜品名称，不能为空。") String dishName
            , @ToolParam(description = "菜品数量，必须大于0") int quantity) {
        // 校验失败直接返回错误结果（不抛异常），模型能看懂并转述给用户
        if (dishName == null || dishName.isBlank() || !validateDishName(dishName) || quantity < 1) {
            return new OrderResult("下单失败，菜品名不能为空且数量必须大于0。", -1);
        }
        // 计算总价 = 单价 x 数量
        int amount = dishList
                .stream()
                .filter(d -> d.name.equalsIgnoreCase(dishName))
                .mapToInt(d -> d.price * quantity)
                .sum();
        return new OrderResult("下单成功。", amount);

    }

    /** 校验菜名是否在菜单中（忽略大小写）。 */
    private boolean validateDishName(String dishName) {
        return dishList.stream().anyMatch(dish -> dish.name.equalsIgnoreCase(dishName));
    }

    /** 菜品信息：名称 + 单价。 */
    public record DishInfo(String name, int price) {
    }

    /** 搜索结果：提示信息 + 命中的菜品列表。 */
    public record SearchResult(String message, List<DishInfo> dishList) {
    }

    /** 下单结果：提示信息 + 总金额。 */
    public record OrderResult(String message, int amount) {
    }
}
