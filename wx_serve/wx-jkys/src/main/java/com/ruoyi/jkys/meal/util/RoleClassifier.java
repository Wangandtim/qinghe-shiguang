package com.ruoyi.jkys.meal.util;

import com.ruoyi.jkys.domain.WxDish;

/**
 * 轻量角色标签：主食重 / 蛋白丰富 / 果蔬。
 * 一道菜可以同时拥有多个标签，例如牛奶燕麦粥=主食重+蛋白丰富，牛肉面=主食重+蛋白丰富+果蔬。
 */
public final class RoleClassifier
{
    private static final String[] STAPLE = {
            "粥", "饭", "面", "馒头", "包子", "饼", "玉米", "红薯", "山药",
            "燕麦", "小米", "米粉", "粉丝", "荞麦", "挂面", "小麦粉", "马铃薯",
            "土豆", "芋头", "紫薯", "藜麦", "全麦", "面包"
    };

    private static final String[] PROTEIN = {
            "蛋", "奶", "酸奶", "豆浆", "豆腐", "豆干", "千张", "腐竹",
            "肉", "鱼", "虾", "蟹", "贝", "蛤蜊", "鱿鱼", "海参",
            "鸡", "鸭", "鹅", "牛", "羊", "猪", "排骨", "五花",
            "火腿", "培根", "香肠", "坚果", "花生", "核桃", "杏仁", "腰果", "榛子", "芝麻"
    };

    private static final String[] VEG_FRUIT = {
            "蔬菜", "菜", "瓜", "茄", "椒", "菇", "菌", "木耳", "海带", "紫菜",
            "萝卜", "白菜", "菠菜", "西兰花", "豆角", "芹菜", "韭菜", "洋葱",
            "番茄", "苹果", "香蕉", "草莓", "水果", "沙拉", "胡萝卜", "冬瓜",
            "南瓜", "苦瓜", "秋葵", "莲藕", "竹笋", "芦笋", "生菜", "黄瓜", "青椒", "茄子"
    };

    private RoleClassifier()
    {
    }

    public static boolean isStapleHeavy(WxDish dish)
    {
        return containsAny(dish, STAPLE);
    }

    public static boolean isProteinRich(WxDish dish)
    {
        return containsAny(dish, PROTEIN);
    }

    public static boolean isVegRich(WxDish dish)
    {
        return containsAny(dish, VEG_FRUIT);
    }

    private static boolean containsAny(WxDish dish, String[] keywords)
    {
        if (dish == null)
        {
            return false;
        }
        return containsAny(roleText(dish), keywords);
    }

    /**
     * 角色判断忽略烹调油：花生油/芝麻油里虽然含“花生/芝麻”，但不能把蔬菜判成蛋白菜。
     */
    private static String roleText(WxDish dish)
    {
        String text = (dish.getDishName() == null ? "" : dish.getDishName())
                + " " + (dish.getDishIngredients() == null ? "" : dish.getDishIngredients());
        return text.replace("花生油", "")
                .replace("芝麻油", "")
                .replace("橄榄油", "")
                .replace("菜籽油", "")
                .replace("玉米油", "")
                .replace("大豆油", "")
                .replace("葵花籽油", "")
                .replace("黄油", "");
    }

    private static boolean containsAny(String text, String[] keywords)
    {
        if (text == null || text.isEmpty())
        {
            return false;
        }
        for (String keyword : keywords)
        {
            if (text.contains(keyword))
            {
                return true;
            }
        }
        return false;
    }
}
