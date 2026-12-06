package com.ruoyi.jkys.meal.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.ruoyi.jkys.domain.WxDish;

/**
 * 按 dish_ingredients 关键词做忌口过滤。
 */
public final class PreferenceFilter
{
    public static final List<String> KNOWN_PREFERENCES = Collections.unmodifiableList(Arrays.asList(
            "vegetarian", "no_seafood", "no_beef", "no_pork", "no_egg_dairy", "no_peanut_nut"));

    private static final String[] VEGETARIAN = {
            "猪", "牛腩", "牛肉", "牛里脊", "牛排", "牛腱", "羊", "鸭", "鹅",
            "排骨", "五花", "肉丝", "肉末", "里脊", "培根", "火腿", "香肠",
            "鸡胸", "鸡腿", "鸡翅", "鸡爪", "鸡丁", "鸡肉", "鸡块", "鸡排", "滑鸡",
            "鱼", "虾", "蟹", "贝", "蛤蜊", "鱿鱼", "海参", "鲈鱼", "草鱼",
            "鲫鱼", "鲤鱼", "鲢鱼", "鳙鱼", "鳜鱼", "黄鳝", "扇贝", "河蟹", "基围虾", "虾仁"
    };

    private static final String[] NO_SEAFOOD = {
            "鱼", "虾", "蟹", "贝", "蛤蜊", "鱿鱼", "海参", "鲈鱼", "草鱼",
            "鲫鱼", "鲤鱼", "鲢鱼", "鳙鱼", "鳜鱼", "黄鳝", "扇贝", "河蟹", "基围虾", "虾仁"
    };

    private static final String[] NO_BEEF = {
            "牛腩", "牛肉", "牛里脊", "牛排", "牛腱"
    };

    private static final String[] NO_PORK = {
            "猪", "排骨", "五花", "猪蹄", "猪肝", "猪里脊", "猪瘦肉", "猪小排"
    };

    private static final String[] NO_EGG_DAIRY = {
            "蛋", "牛奶", "酸奶", "奶酪", "黄油", "炼乳", "奶粉"
    };

    private static final String[] NO_PEANUT_NUT = {
            "花生", "核桃", "杏仁", "腰果", "榛子", "芝麻", "南瓜子", "葵花子", "板栗", "开心果", "松子"
    };

    private PreferenceFilter()
    {
    }

    public static Set<String> parse(String value)
    {
        Set<String> result = new LinkedHashSet<String>();
        if (value == null || value.trim().isEmpty())
        {
            return result;
        }
        for (String part : value.split(","))
        {
            String code = part.trim();
            if (KNOWN_PREFERENCES.contains(code))
            {
                result.add(code);
            }
        }
        return result;
    }

    public static boolean matches(WxDish dish, Set<String> preferences)
    {
        if (dish == null || preferences == null || preferences.isEmpty())
        {
            return true;
        }
        String text = dish.getDishIngredients();
        if (text == null || text.trim().isEmpty())
        {
            text = dish.getDishName();
        }
        if (text == null)
        {
            return true;
        }
        for (String code : preferences)
        {
            if (!matchesCode(text, code))
            {
                return false;
            }
        }
        return true;
    }

    private static boolean matchesCode(String text, String code)
    {
        if ("vegetarian".equals(code))
        {
            return !containsAny(text, VEGETARIAN);
        }
        if ("no_seafood".equals(code))
        {
            return !containsAny(text, NO_SEAFOOD);
        }
        if ("no_beef".equals(code))
        {
            return !containsAny(text, NO_BEEF);
        }
        if ("no_pork".equals(code))
        {
            return !containsAny(text, NO_PORK);
        }
        if ("no_egg_dairy".equals(code))
        {
            return !containsAny(text, NO_EGG_DAIRY);
        }
        if ("no_peanut_nut".equals(code))
        {
            return !containsAny(text, NO_PEANUT_NUT);
        }
        return true;
    }

    private static boolean containsAny(String text, String[] keywords)
    {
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
