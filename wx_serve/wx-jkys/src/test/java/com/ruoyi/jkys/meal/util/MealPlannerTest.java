package com.ruoyi.jkys.meal.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.meal.domain.MealDish;
import com.ruoyi.jkys.meal.domain.MealSlot;
import com.ruoyi.jkys.meal.domain.MealTargets;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MealPlannerTest
{
    @Test
    public void firstDinnerSetHitsTargetRangeWithPortions()
    {
        List<WxDish> dinner = new ArrayList<WxDish>();
        dinner.add(dish(52L, "黑椒香煎鸡胸", "晚餐", "煎", 184.4, 92, 21.7, 12.6, 0.9, 0.0, "鸡胸肉80g、橄榄油10g"));
        dinner.add(dish(54L, "藜麦糙米饭", "晚餐", "蒸", 300.0, 170, 2.9, 0.6, 41.2, 2.1, "藜麦60g、糙米20g"));
        dinner.add(dish(56L, "陈醋拌木耳", "晚餐", "凉拌", 150.0, 215, 2.1, 4.4, 5.6, 3.0, "木耳200g、芝麻油5g"));
        MealTargets target = new MealTargets(760, 23, 23, 116, 10);
        List<MealSlot> top = MealPlanner.topCandidates("晚餐", target, dinner, dinner,
                Collections.<String>emptySet(), Collections.<Long>emptySet());
        assertFalse(top.isEmpty());
        MealSlot slot = find(top, 52L, 54L, 56L);
        assertTrue(slot != null);
        assertDinnerRange(slot);
        assertPortionScales(slot);
    }

    @Test
    public void secondDinnerSetHitsTargetRangeWithPortions()
    {
        List<WxDish> dinner = new ArrayList<WxDish>();
        dinner.add(dish(53L, "虾仁蒸蛋", "晚餐", "蒸", 257.9, 118, 15.9, 11.3, 14.2, 0.0, "虾仁55g、鸡蛋55g、芝麻油8g"));
        dinner.add(dish(55L, "黑米杂粮饭", "晚餐", "蒸", 290.0, 165, 2.7, 0.6, 40.9, 1.5, "黑米60g、糙米20g"));
        dinner.add(dish(57L, "白灼芥蓝", "晚餐", "凉拌", 141.0, 264, 2.8, 3.4, 3.8, 3.3, "芥蓝250g、芝麻油9g"));
        MealTargets target = new MealTargets(760, 23, 23, 116, 10);
        List<MealSlot> top = MealPlanner.topCandidates("晚餐", target, dinner, dinner,
                Collections.<String>emptySet(), Collections.<Long>emptySet());
        assertFalse(top.isEmpty());
        MealSlot slot = find(top, 53L, 55L, 57L);
        assertTrue(slot != null);
        assertDinnerRange(slot);
        assertPortionScales(slot);
    }

    @Test
    public void breakfastRejectsTwoStapleHeavyDishes()
    {
        List<WxDish> breakfast = new ArrayList<WxDish>();
        breakfast.add(dish(1L, "牛奶燕麦粥", "早餐", "煮", 231.4, 230, 4.2, 3.2, 14.4, 0.8, "纯牛奶200g、燕麦片30g"));
        breakfast.add(dish(2L, "小米粥", "早餐", "煮", 144.4, 390, 0.9, 0.3, 7.7, 0.2, "小米40g"));
        breakfast.add(dish(3L, "水煮蛋", "早餐", "煮", 69.5, 50, 13.1, 8.6, 2.4, 0.0, "鸡蛋50g"));
        breakfast.add(dish(4L, "蒸红薯", "早餐", "蒸", 122.0, 200, 0.7, 0.2, 15.3, 0.0, "红薯200g"));
        MealTargets target = new MealTargets(660, 20, 20, 101, 8);
        List<MealSlot> top = MealPlanner.topCandidates("早餐", target, breakfast, breakfast,
                Collections.<String>emptySet(), Collections.<Long>emptySet());
        for (MealSlot slot : top) {
            assertFalse(contains(slot, 1L) && contains(slot, 2L));
        }
    }

    @Test
    public void lunchRejectsTwoProteinRichDishes()
    {
        List<WxDish> lunch = new ArrayList<WxDish>();
        lunch.add(dish(11L, "番茄炒蛋", "午餐", "炒", 258.9, 310, 4.8, 6.1, 2.9, 0.0, "番茄200g、鸡蛋100g、花生油10g"));
        lunch.add(dish(15L, "麻婆豆腐", "午餐", "炒", 273.8, 238, 8.2, 8.1, 3.0, 0.0, "豆腐200g、牛肉30g"));
        lunch.add(dish(35L, "杂粮饭", "午餐", "蒸", 449.3, 380, 2.8, 0.7, 25.7, 0.8, "稻米50g、糙米50g"));
        MealTargets target = new MealTargets(950, 29, 28, 144, 12);
        List<MealSlot> top = MealPlanner.topCandidates("午餐", target, lunch, lunch,
                Collections.<String>emptySet(), Collections.<Long>emptySet());
        for (MealSlot slot : top) {
            assertFalse(contains(slot, 11L) && contains(slot, 15L));
        }
    }

    @Test
    public void relaxedFallbackAllowsTwoProteinsWhenStrictInfeasible()
    {
        List<WxDish> lunch = new ArrayList<WxDish>();
        lunch.add(dish(11L, "番茄炒蛋", "午餐", "炒", 258.9, 310, 4.8, 6.1, 2.9, 0.0, "番茄200g、鸡蛋100g"));
        lunch.add(dish(15L, "麻婆豆腐", "午餐", "炒", 273.8, 238, 8.2, 8.1, 3.0, 0.0, "豆腐200g、牛肉30g"));
        MealTargets target = new MealTargets(950, 46, 23, 95, 10);
        List<MealSlot> top = MealPlanner.topCandidates("午餐", target, lunch, lunch,
                Collections.<String>emptySet(), Collections.<Long>emptySet());
        assertFalse(top.isEmpty());
        assertEquals(2, top.get(0).getDishes().size());
    }

    @Test
    public void dayOptimizerStableForSameSeedAndChangesForDifferentSeed()
    {
        List<WxDish> breakfast = breakfastPool();
        List<WxDish> lunch = lunchPool();
        List<WxDish> dinner = dinnerPool();
        List<WxDish> snack = snackPool();
        List<WxDish> dinnerSide = new ArrayList<WxDish>(dinner);
        dinnerSide.addAll(snack);
        MealTargets daily = new MealTargets(2370, 72, 71, 361, 30);
        MealTargets bTarget = new MealTargets(660, 20, 20, 101, 8);
        MealTargets lTarget = new MealTargets(950, 29, 28, 144, 12);
        MealTargets dTarget = new MealTargets(760, 23, 23, 116, 10);

        List<MealSlot> b = MealPlanner.topCandidates("早餐", bTarget, breakfast, breakfast,
                Collections.<String>emptySet(), Collections.<Long>emptySet());
        List<MealSlot> l = MealPlanner.topCandidates("午餐", lTarget, lunch, lunch,
                Collections.<String>emptySet(), Collections.<Long>emptySet());
        List<MealSlot> d = MealPlanner.topCandidates("晚餐", dTarget, dinner, dinnerSide,
                Collections.<String>emptySet(), Collections.<Long>emptySet());

        MealPlanner.DayPlan first = MealPlanner.optimizeDay(daily, "day-seed", true, b, l, d);
        MealPlanner.DayPlan second = MealPlanner.optimizeDay(daily, "day-seed", true, b, l, d);
        assertFalse(first.getMeals().isEmpty());
        assertEquals(dayKey(first), dayKey(second));

        boolean changed = false;
        for (int i = 1; i <= 10 && !changed; i++) {
            MealPlanner.DayPlan other = MealPlanner.optimizeDay(daily, "day-seed-" + i, true, b, l, d);
            changed = !dayKey(first).equals(dayKey(other));
        }
        assertTrue(changed);
    }

    private static MealSlot find(List<MealSlot> slots, Long... ids)
    {
        for (MealSlot slot : slots) {
            boolean all = true;
            for (Long id : ids) {
                if (!contains(slot, id)) { all = false; break; }
            }
            if (all) return slot;
        }
        return null;
    }

    private static boolean contains(MealSlot slot, Long id)
    {
        for (MealDish dish : slot.getDishes()) {
            if (dish.getDishId().equals(id)) return true;
        }
        return false;
    }

    private static void assertDinnerRange(MealSlot slot)
    {
        assertTrue(slot.getActual().getKcal() >= 646 && slot.getActual().getKcal() <= 874);
        assertTrue(slot.getActual().getProtein() >= 19.5 && slot.getActual().getProtein() <= 26.5);
        assertTrue(slot.getActual().getFat() >= 19.5 && slot.getActual().getFat() <= 26.5);
        assertTrue(slot.getActual().getCarb() >= 98.6 && slot.getActual().getCarb() <= 133.0);
        assertTrue(slot.getActual().getFiber() >= 8.0);
    }

    private static void assertPortionScales(MealSlot slot)
    {
        for (MealDish dish : slot.getDishes()) {
            assertTrue(dish.getPortion() >= 0.6 && dish.getPortion() <= 1.2);
            assertTrue(dish.getGrams() > 0);
        }
    }

    private static String slotKey(MealSlot slot)
    {
        StringBuilder builder = new StringBuilder();
        for (MealDish dish : slot.getDishes()) {
            builder.append(dish.getDishId()).append("@").append(dish.getPortion()).append(",");
        }
        return builder.toString();
    }

    private static String dayKey(MealPlanner.DayPlan plan)
    {
        StringBuilder builder = new StringBuilder();
        for (MealSlot slot : plan.getMeals()) {
            builder.append(slot.getMealType()).append(":");
            for (MealDish dish : slot.getDishes()) {
                builder.append(dish.getDishId()).append("@").append(dish.getPortion()).append(",");
            }
            builder.append("|");
        }
        return builder.toString();
    }

    private static List<WxDish> breakfastPool()
    {
        List<WxDish> result = new ArrayList<WxDish>();
        result.add(dish(1L, "牛奶燕麦粥", "早餐", "煮", 231.4, 230, 4.2, 3.2, 14.4, 0.8, "纯牛奶200g、燕麦片30g"));
        result.add(dish(2L, "小米粥", "早餐", "煮", 144.4, 390, 0.9, 0.3, 7.7, 0.2, "小米40g"));
        result.add(dish(3L, "水煮蛋", "早餐", "煮", 69.5, 50, 13.1, 8.6, 2.4, 0.0, "鸡蛋50g"));
        result.add(dish(4L, "蒸红薯", "早餐", "蒸", 122.0, 200, 0.7, 0.2, 15.3, 0.0, "红薯200g"));
        result.add(dish(5L, "番茄鸡蛋面", "早餐", "煮", 430.4, 315, 5.2, 3.2, 22.3, 0.3, "面条100g、番茄100g、鸡蛋50g"));
        result.add(dish(6L, "酸奶水果杯", "早餐", "拌", 191.5, 250, 2.2, 1.6, 13.6, 0.5, "酸奶150g、水果100g"));
        return result;
    }

    private static List<WxDish> lunchPool()
    {
        List<WxDish> result = new ArrayList<WxDish>();
        result.add(dish(11L, "番茄炒蛋", "午餐", "炒", 258.9, 310, 4.8, 6.1, 2.9, 0.0, "番茄200g、鸡蛋100g"));
        result.add(dish(15L, "麻婆豆腐", "午餐", "炒", 273.8, 238, 8.2, 8.1, 3.0, 0.0, "豆腐200g、牛肉30g"));
        result.add(dish(18L, "清蒸鲈鱼", "午餐", "蒸", 254.9, 205, 18.1, 5.8, 0.0, 0.0, "鲈鱼200g"));
        result.add(dish(19L, "白灼虾", "午餐", "煮", 202.0, 200, 18.2, 1.4, 3.9, 0.0, "虾200g"));
        result.add(dish(23L, "蒜蓉西兰花", "午餐", "炒", 138.7, 218, 3.4, 4.2, 4.7, 0.1, "西兰花200g"));
        result.add(dish(33L, "牛肉面", "午餐", "煮", 652.6, 433, 6.0, 6.3, 17.6, 0.2, "面100g、牛腩80g"));
        result.add(dish(35L, "杂粮饭", "午餐", "蒸", 449.3, 380, 2.8, 0.7, 25.7, 0.8, "杂粮100g"));
        result.add(dish(60L, "白灼菠菜", "午餐", "凉拌", 101.0, 205, 2.9, 2.4, 3.9, 2.0, "菠菜200g"));
        result.add(dish(61L, "白灼西兰花", "午餐", "凉拌", 99.0, 205, 3.9, 2.4, 3.9, 2.9, "西兰花200g"));
        return result;
    }

    private static List<WxDish> dinnerPool()
    {
        List<WxDish> result = new ArrayList<WxDish>();
        result.add(dish(41L, "白菜豆腐汤", "晚餐", "炖", 132.0, 602, 1.5, 1.3, 1.4, 0.2, "白菜150g、豆腐100g"));
        result.add(dish(42L, "海带豆腐汤", "晚餐", "炖", 108.5, 502, 1.4, 1.5, 0.9, 0.0, "海带50g、豆腐100g"));
        result.add(dish(43L, "冬瓜虾仁汤", "晚餐", "炖", 137.5, 602, 1.8, 0.4, 3.1, 0.0, "冬瓜200g、虾仁50g"));
        result.add(dish(44L, "香菇青菜", "晚餐", "炒", 120.7, 288, 1.6, 3.1, 3.1, 0.9, "香菇80g、小白菜200g"));
        result.add(dish(45L, "清蒸鸡胸肉", "晚餐", "蒸", 179.3, 155, 23.8, 1.9, 0.9, 0.1, "鸡胸肉150g"));
        result.add(dish(52L, "黑椒香煎鸡胸", "晚餐", "煎", 184.4, 92, 21.7, 12.6, 0.9, 0.0, "鸡胸肉80g"));
        result.add(dish(53L, "虾仁蒸蛋", "晚餐", "蒸", 257.9, 118, 15.9, 11.3, 14.2, 0.0, "虾仁55g、鸡蛋55g"));
        result.add(dish(54L, "藜麦糙米饭", "晚餐", "蒸", 300.0, 170, 2.9, 0.6, 41.2, 2.1, "藜麦60g、糙米20g"));
        result.add(dish(55L, "黑米杂粮饭", "晚餐", "蒸", 290.0, 165, 2.7, 0.6, 40.9, 1.5, "黑米60g、糙米20g"));
        result.add(dish(56L, "陈醋拌木耳", "晚餐", "凉拌", 150.0, 215, 2.1, 4.4, 5.6, 3.0, "木耳200g"));
        result.add(dish(57L, "白灼芥蓝", "晚餐", "凉拌", 141.0, 264, 2.8, 3.4, 3.8, 3.3, "芥蓝250g"));
        return result;
    }

    private static List<WxDish> snackPool()
    {
        List<WxDish> result = new ArrayList<WxDish>();
        result.add(dish(46L, "水果沙拉", "加餐", "拌", 173.0, 250, 1.2, 0.8, 15.4, 1.4, "水果150g、酸奶50g"));
        result.add(dish(47L, "蔬菜沙拉", "加餐", "拌", 80.0, 255, 1.1, 2.2, 2.3, 0.1, "生菜100g、番茄100g"));
        result.add(dish(48L, "坚果酸奶", "加餐", "拌", 222.5, 165, 4.1, 7.3, 13.6, 0.8, "酸奶150g、坚果15g"));
        result.add(dish(49L, "水煮玉米", "加餐", "煮", 224.0, 200, 4.0, 1.2, 22.8, 2.9, "玉米200g"));
        result.add(dish(50L, "蒸山药", "加餐", "蒸", 114.0, 200, 1.9, 0.2, 12.4, 0.8, "山药200g"));
        result.add(dish(51L, "苹果", "加餐", "生食", 106.0, 200, 0.4, 0.2, 13.7, 1.7, "苹果200g"));
        return result;
    }

    private static WxDish dish(Long id, String name, String mealType, String cooking,
                               double totalKcal, double weight, double protein, double fat,
                               double carb, double fiber, String ingredients)
    {
        WxDish dish = new WxDish();
        dish.setDishId(id);
        dish.setDishName(name);
        dish.setMealType(mealType);
        dish.setCookingMethod(cooking);
        dish.setDishPic("/profile/upload/test/" + id + ".jpg");
        dish.setDishNl((long) Math.round(totalKcal / weight * 100));
        dish.setDishTotalKcal(BigDecimal.valueOf(totalKcal));
        dish.setDishWeight(BigDecimal.valueOf(weight));
        dish.setDishDbz(BigDecimal.valueOf(protein));
        dish.setDishZf(BigDecimal.valueOf(fat));
        dish.setDishTs(BigDecimal.valueOf(carb));
        dish.setDishQw(BigDecimal.valueOf(fiber));
        dish.setDishIngredients(ingredients);
        return dish;
    }
}
