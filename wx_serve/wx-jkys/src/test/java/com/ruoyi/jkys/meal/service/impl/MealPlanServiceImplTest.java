package com.ruoyi.jkys.meal.service.impl;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.domain.WxUserinfo;
import com.ruoyi.jkys.mapper.WxDishMapper;
import com.ruoyi.jkys.mapper.WxUserinfoMapper;
import com.ruoyi.jkys.meal.domain.MealDish;
import com.ruoyi.jkys.meal.domain.MealPlanResponse;
import com.ruoyi.jkys.meal.domain.MealSlot;
import com.ruoyi.jkys.meal.util.RoleClassifier;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MealPlanServiceImplTest
{
    private final MealPlanServiceImpl service = new MealPlanServiceImpl();
    private final List<WxDish> breakfast = new ArrayList<WxDish>();
    private final List<WxDish> lunch = new ArrayList<WxDish>();
    private final List<WxDish> dinner = new ArrayList<WxDish>();
    private final List<WxDish> snack = new ArrayList<WxDish>();
    private WxUserinfo currentUser;
    private WxUserinfo completeUser;
    private WxUserinfo incompleteUser;
    private WxUserinfo highProteinUser;

    @Before
    public void setup() throws Exception
    {
        completeUser = user("青禾餐单测试", "男", "1996-01-01", "172", "60", "moderate", "maintain");
        completeUser.setUserId(100L);
        incompleteUser = user("青禾体验同学", "男", "1996-01-01", "172", "60", null, null);
        incompleteUser.setUserId(6L);
        highProteinUser = user("高蛋白测试", "男", "1994-01-01", "180", "90", "moderate", "lose");
        highProteinUser.setUserId(101L);
        currentUser = completeUser;

        breakfast.add(dish(1L, "牛奶燕麦粥", "早餐", "煮", 231.4, 230, 4.2, 3.2, 14.4, 0.8, "纯牛奶200g、燕麦片30g"));
        breakfast.add(dish(2L, "小米粥", "早餐", "煮", 144.4, 390, 0.9, 0.3, 7.7, 0.2, "小米40g"));
        breakfast.add(dish(3L, "水煮蛋", "早餐", "煮", 69.5, 50, 13.1, 8.6, 2.4, 0.0, "鸡蛋50g"));
        breakfast.add(dish(4L, "蒸红薯", "早餐", "蒸", 122.0, 200, 0.7, 0.2, 15.3, 0.0, "红薯200g"));
        breakfast.add(dish(5L, "番茄鸡蛋面", "早餐", "煮", 430.4, 315, 5.2, 3.2, 22.3, 0.3, "面条100g、番茄100g、鸡蛋50g、花生油5g"));
        breakfast.add(dish(6L, "酸奶水果杯", "早餐", "拌", 191.5, 250, 2.2, 1.6, 13.6, 0.5, "酸奶150g、草莓50g、香蕉50g"));
        breakfast.add(dish(7L, "牛奶", "早餐", "饮", 108.0, 200, 3.2, 3.4, 3.4, 0.0, "纯牛奶200g"));
        breakfast.add(dish(8L, "豆浆", "早餐", "饮", 77.0, 250, 7.5, 4.0, 1.2, 0.3, "黄豆20g、水"));

        lunch.add(dish(11L, "番茄炒蛋", "午餐", "炒", 258.9, 310, 4.8, 6.1, 2.9, 0.0, "番茄200g、鸡蛋100g、花生油10g"));
        lunch.add(dish(15L, "麻婆豆腐", "午餐", "炒", 273.8, 238, 8.2, 8.1, 3.0, 0.0, "豆腐200g、牛肉30g、花生油8g"));
        lunch.add(dish(18L, "清蒸鲈鱼", "午餐", "蒸", 254.9, 205, 18.1, 5.8, 0.0, 0.0, "鲈鱼200g、花生油5g"));
        lunch.add(dish(19L, "白灼虾", "午餐", "煮", 202.0, 200, 18.2, 1.4, 3.9, 0.0, "基围虾200g"));
        lunch.add(dish(23L, "蒜蓉西兰花", "午餐", "炒", 138.7, 218, 3.4, 4.2, 4.7, 0.1, "西兰花200g、大蒜10g、花生油8g"));
        lunch.add(dish(33L, "牛肉面", "午餐", "煮", 652.6, 433, 6.0, 6.3, 17.6, 0.2, "挂面100g、牛腩80g、小白菜50g、花生油3g"));
        lunch.add(dish(35L, "杂粮饭", "午餐", "蒸", 449.3, 380, 2.8, 0.7, 25.7, 0.8, "稻米50g、糙米50g、黑米30g"));
        lunch.add(dish(60L, "白灼菠菜", "午餐", "凉拌", 101.0, 205, 2.9, 2.4, 3.9, 2.0, "菠菜200g、芝麻油5g"));
        lunch.add(dish(61L, "白灼西兰花", "午餐", "凉拌", 99.0, 205, 3.9, 2.4, 3.9, 2.9, "西兰花200g、芝麻油5g"));

        dinner.add(dish(41L, "白菜豆腐汤", "晚餐", "炖", 132.0, 602, 1.5, 1.3, 1.4, 0.2, "大白菜150g、豆腐100g、芝麻油2g"));
        dinner.add(dish(42L, "海带豆腐汤", "晚餐", "炖", 108.5, 502, 1.4, 1.5, 0.9, 0.0, "海带50g、豆腐100g、芝麻油2g"));
        dinner.add(dish(43L, "冬瓜虾仁汤", "晚餐", "炖", 137.5, 602, 1.8, 0.4, 3.1, 0.0, "冬瓜200g、虾仁50g、芝麻油2g"));
        dinner.add(dish(44L, "香菇青菜", "晚餐", "炒", 120.7, 288, 1.6, 3.1, 3.1, 0.9, "香菇80g、小白菜200g、花生油8g"));
        dinner.add(dish(45L, "清蒸鸡胸肉", "晚餐", "蒸", 179.3, 155, 23.8, 1.9, 0.9, 0.1, "鸡胸肉150g、生姜5g"));
        dinner.add(dish(52L, "黑椒香煎鸡胸", "晚餐", "煎", 184.4, 92, 21.7, 12.6, 0.9, 0.0, "鸡胸肉80g、橄榄油10g、黑胡椒2g"));
        dinner.add(dish(53L, "虾仁蒸蛋", "晚餐", "蒸", 257.9, 118, 15.9, 11.3, 14.2, 0.0, "虾仁55g、鸡蛋55g、芝麻油8g"));
        dinner.add(dish(54L, "藜麦糙米饭", "晚餐", "蒸", 300.0, 170, 2.9, 0.6, 41.2, 2.1, "藜麦60g、糙米20g、水"));
        dinner.add(dish(55L, "黑米杂粮饭", "晚餐", "蒸", 290.0, 165, 2.7, 0.6, 40.9, 1.5, "黑米60g、糙米20g、水"));
        dinner.add(dish(56L, "陈醋拌木耳", "晚餐", "凉拌", 150.0, 215, 2.1, 4.4, 5.6, 3.0, "木耳200g、陈醋10g、芝麻油5g"));
        dinner.add(dish(57L, "白灼芥蓝", "晚餐", "凉拌", 141.0, 264, 2.8, 3.4, 3.8, 3.3, "芥蓝250g、芝麻油9g、蒜5g"));

        snack.add(dish(46L, "水果沙拉", "加餐", "拌", 173.0, 250, 1.2, 0.8, 15.4, 1.4, "苹果100g、香蕉50g、猕猴桃50g、酸奶50g"));
        snack.add(dish(47L, "蔬菜沙拉", "加餐", "拌", 80.0, 255, 1.1, 2.2, 2.3, 0.1, "生菜100g、番茄100g、黄瓜50g、橄榄油5g"));
        snack.add(dish(48L, "坚果酸奶", "加餐", "拌", 222.5, 165, 4.1, 7.3, 13.6, 0.8, "酸奶150g、核桃10g、杏仁5g"));
        snack.add(dish(49L, "水煮玉米", "加餐", "煮", 224.0, 200, 4.0, 1.2, 22.8, 2.9, "玉米200g"));
        snack.add(dish(50L, "蒸山药", "加餐", "蒸", 114.0, 200, 1.9, 0.2, 12.4, 0.8, "山药200g"));
        snack.add(dish(51L, "苹果", "加餐", "生食", 106.0, 200, 0.4, 0.2, 13.7, 1.7, "苹果200g"));

        WxUserinfoMapper userMapper = (WxUserinfoMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{WxUserinfoMapper.class},
                (proxy, method, args) -> {
                    if ("selectWxUserinfoByUserNk".equals(method.getName())) {
                        return currentUser;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        WxDishMapper dishMapper = (WxDishMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{WxDishMapper.class},
                (proxy, method, args) -> {
                    if ("selectWxDishList".equals(method.getName())) {
                        WxDish query = (WxDish) args[0];
                        if ("早餐".equals(query.getMealType())) return breakfast;
                        if ("午餐".equals(query.getMealType())) return lunch;
                        if ("晚餐".equals(query.getMealType())) return dinner;
                        if ("加餐".equals(query.getMealType())) return snack;
                        return Collections.emptyList();
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        inject("wxUserinfoMapper", userMapper);
        inject("wxDishMapper", dishMapper);
    }

    @Test
    public void incompleteProfileReturnsMissingFieldsAndNoMeals()
    {
        currentUser = incompleteUser;
        MealPlanResponse response = service.daily("青禾体验同学", "2026-11-04", "");
        assertFalse(response.isProfileComplete());
        assertNull(response.getTargets());
        assertTrue(response.getMissingFields().contains("activityLevel"));
        assertTrue(response.getMissingFields().contains("fitnessGoal"));
        assertTrue(response.getMeals().isEmpty());
    }

    @Test
    public void completeProfileReturnsThreeMealsWithPortionsAndTargets()
    {
        MealPlanResponse response = service.daily("青禾餐单测试", "2026-11-04", "");
        assertTrue(response.isProfileComplete());
        assertNotNull(response.getTargets());
        assertEquals(2370, response.getTargets().getKcal().intValue());
        assertEquals(72, response.getTargets().getProtein().intValue());
        assertEquals(71, response.getTargets().getFat().intValue());
        assertEquals(361, response.getTargets().getCarb().intValue());
        assertEquals(30, response.getTargets().getFiber().intValue());
        assertEquals(3, response.getMeals().size());
        Set<Long> allIds = new HashSet<Long>();
        for (MealSlot meal : response.getMeals()) {
            assertTrue(meal.getDishes().size() >= 2 && meal.getDishes().size() <= 3);
            for (MealDish dish : meal.getDishes()) {
                assertTrue("duplicate dish " + dish.getDishId(), allIds.add(dish.getDishId()));
                assertNotNull(dish.getPic());
                assertTrue(dish.getPortion() >= 0.6 && dish.getPortion() <= 1.2);
                assertTrue(dish.getGrams() > 0);
            }
        }
        assertNotNull(response.getNote());
    }

    @Test
    public void highProteinUserCanUseTwoProteinDinner()
    {
        currentUser = highProteinUser;
        MealPlanResponse response = service.daily("高蛋白测试", "2026-11-04", "");
        assertTrue(response.isProfileComplete());
        MealSlot dinner = response.getMeals().get(2);
        int proteinDishes = 0;
        for (MealDish dish : dinner.getDishes()) {
            WxDish source = find(dinner, dish.getDishId());
            if (source != null && RoleClassifier.isProteinRich(source)) proteinDishes++;
        }
        assertTrue(dinner.getActual().getProtein() >= 39.0);
        assertTrue(response.getNote() != null);
    }

    @Test
    public void swapReturnsOneMealAndKeepsOtherMealsFixed()
    {
        MealPlanResponse response = service.daily("青禾餐单测试", "2026-11-04", "");
        MealSlot lunch = response.getMeals().get(1);
        List<Long> currentIds = ids(lunch);
        String exclude = joinIds(currentIds);
        MealSlot breakfast = response.getMeals().get(0);
        MealSlot dinner = response.getMeals().get(2);
        String keepIds = joinIds(ids(breakfast)) + "," + joinIds(ids(dinner));
        String keepPortions = joinPortions(breakfast) + "," + joinPortions(dinner);

        MealSlot swapped = service.swap("青禾餐单测试", "2026-11-04", "午餐", "swap-1",
                exclude, keepIds, keepPortions);
        assertEquals("午餐", swapped.getMealType());
        assertTrue(swapped.getDishes().size() >= 2 && swapped.getDishes().size() <= 3);
        for (MealDish dish : swapped.getDishes()) {
            assertFalse(currentIds.contains(dish.getDishId()));
            assertTrue(dish.getPortion() >= 0.6 && dish.getPortion() <= 1.2);
        }
    }

    @Test
    public void sameNonceIsStableAndDifferentNonceChangesMealOrPortion()
    {
        MealPlanResponse first = service.daily("青禾餐单测试", "2026-11-04", "same");
        MealPlanResponse second = service.daily("青禾餐单测试", "2026-11-04", "same");
        assertEquals(planKey(first), planKey(second));

        boolean changed = false;
        for (int i = 1; i <= 10 && !changed; i++) {
            MealPlanResponse other = service.daily("青禾餐单测试", "2026-11-04", "same-" + i);
            changed = !planKey(first).equals(planKey(other));
        }
        assertTrue(changed);
    }

    @Test
    public void lightFemaleMaintainProfileReturnsThreeMeals()
    {
        currentUser = user("轻体重女维持", "女", "2001-01-01", "160", "45", "light", "maintain");
        MealPlanResponse response = service.daily("轻体重女维持", "2026-11-04", "");
        assertTrue(response.isProfileComplete());
        assertEquals(3, response.getMeals().size());
    }

    @Test
    public void seventyFiveKgMaleLoseProfileReturnsThreeMeals()
    {
        currentUser = user("七五男减脂", "男", "1990-01-01", "178", "75", "moderate", "lose");
        MealPlanResponse response = service.daily("七五男减脂", "2026-11-04", "");
        assertTrue(response.isProfileComplete());
        assertEquals(3, response.getMeals().size());
        assertTrue(response.getTargets().getKcal() >= 1500);
    }

    @Test
    public void underweightBmiForcesMaintainGoal()
    {
        currentUser = user("低BMI用户", "女", "2001-01-01", "170", "45", "light", "lose");
        MealPlanResponse response = service.daily("低BMI用户", "2026-11-04", "");
        assertTrue(response.isProfileComplete());
        assertEquals("维持", response.getProfile().getGoalLabel());
        assertTrue(response.getNote().contains("BMI"));
    }

    @Test
    public void gainProfileReturnsThreeMeals()
    {
        currentUser = user("增肌用户", "男", "1996-01-01", "172", "60", "moderate", "gain");
        MealPlanResponse response = service.daily("增肌用户", "2026-11-04", "");
        assertTrue(response.isProfileComplete());
        assertEquals(3, response.getMeals().size());
        assertTrue(response.getTargets().getKcal() > 2400);
    }

    @Test
    public void invalidDateAndEmptyUserAreRejected()
    {
        try {
            service.daily("青禾餐单测试", "2026/11/04", "");
            assertTrue("expected IllegalArgumentException", false);
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().contains("yyyy-MM-dd"));
        }
        try {
            service.daily("", "2026-11-04", "");
            assertTrue("expected IllegalArgumentException", false);
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage().contains("用户昵称"));
        }
    }

    private WxDish find(MealSlot slot, Long id)
    {
        for (WxDish dish : dinner) {
            if (dish.getDishId().equals(id)) return dish;
        }
        return null;
    }

    private static List<Long> ids(MealSlot slot)
    {
        List<Long> result = new ArrayList<Long>();
        for (MealDish dish : slot.getDishes()) {
            result.add(dish.getDishId());
        }
        return result;
    }

    private static String joinIds(List<Long> ids)
    {
        StringBuilder builder = new StringBuilder();
        for (Long id : ids) {
            if (builder.length() > 0) builder.append(",");
            builder.append(id);
        }
        return builder.toString();
    }

    private static String joinPortions(MealSlot slot)
    {
        StringBuilder builder = new StringBuilder();
        for (MealDish dish : slot.getDishes()) {
            if (builder.length() > 0) builder.append(",");
            builder.append(dish.getPortion());
        }
        return builder.toString();
    }

    private static String planKey(MealPlanResponse response)
    {
        StringBuilder builder = new StringBuilder();
        for (MealSlot meal : response.getMeals()) {
            builder.append(meal.getMealType()).append(":");
            for (MealDish dish : meal.getDishes()) {
                builder.append(dish.getDishId()).append("@").append(dish.getPortion()).append(",");
            }
            builder.append("|");
        }
        return builder.toString();
    }

    private void inject(String name, Object value) throws Exception
    {
        Field field = MealPlanServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, value);
    }

    private static WxUserinfo user(String nickName, String sex, String birthday, String height,
                                   String weight, String activity, String goal)
    {
        WxUserinfo user = new WxUserinfo();
        user.setUserNk(nickName);
        user.setUserName("测试用户");
        user.setUserSex(sex);
        user.setUserBr(birthday);
        user.setUserSg(height);
        user.setUserTz(weight);
        user.setActivityLevel(activity);
        user.setFitnessGoal(goal);
        user.setDietPreferences("");
        return user;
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
