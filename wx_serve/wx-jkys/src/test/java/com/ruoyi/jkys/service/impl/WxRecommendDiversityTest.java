package com.ruoyi.jkys.service.impl;

import com.ruoyi.jkys.domain.RecommendPage;
import com.ruoyi.jkys.domain.WxColl;
import com.ruoyi.jkys.domain.WxFood;
import com.ruoyi.jkys.domain.WxRecord;
import com.ruoyi.jkys.domain.WxUserinfo;
import com.ruoyi.jkys.service.IWxCollService;
import com.ruoyi.jkys.service.IWxFoodService;
import com.ruoyi.jkys.service.IWxRecordService;
import com.ruoyi.jkys.service.IWxUserinfoService;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * 个性化/冷启动多样性回归：同类单页上限、首屏蛋白/蔬菜保障。
 */
public class WxRecommendDiversityTest {

    private final WxRecommendServiceImpl service = new WxRecommendServiceImpl();
    private final List<WxColl> favorites = new ArrayList<>();
    private final List<WxRecord> records = new ArrayList<>();
    private final WxUserinfo userinfo = new WxUserinfo();
    private final List<WxFood> foods = new ArrayList<>();

    @Before
    public void setup() throws Exception {
        foods.addAll(Arrays.asList(
            food(1L, "1", 300L, 5L, 1L, 30L, 2L, null),
            food(2L, "1", 300L, 5L, 1L, 30L, 2L, null),
            food(3L, "1", 300L, 5L, 1L, 30L, 2L, null),
            food(4L, "1", 300L, 5L, 1L, 30L, 2L, null),
            food(5L, "2", 30L, 2L, 0L, 5L, 2L, "低脂,高纤维"),
            food(6L, "3", 150L, 20L, 5L, 0L, 0L, "高蛋白,低脂"),
            food(7L, "6", 100L, 15L, 2L, 10L, 5L, "高蛋白,高纤维")
        ));
        userinfo.setFitnessGoal("lose");
        inject("wxCollService", Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{IWxCollService.class}, (proxy, method, args) -> favorites));
        inject("wxRecordService", Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{IWxRecordService.class}, (proxy, method, args) -> records));
        inject("wxFoodService", Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{IWxFoodService.class}, (proxy, method, args) -> {
                if ("selectWxFoodList".equals(method.getName())) return foods;
                if ("selectWxFoodByFoodId".equals(method.getName())) {
                    return foods.stream().filter(food -> food.getFoodId().equals(args[0])).findFirst().orElse(null);
                }
                throw new UnsupportedOperationException(method.getName());
            }));
        inject("wxUserinfoService", Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{IWxUserinfoService.class}, (proxy, method, args) -> {
                if ("selectWxUserinfoByUserNk".equals(method.getName())) return userinfo;
                throw new UnsupportedOperationException(method.getName());
            }));
    }

    @Test
    public void personalizedForYouCapsSameCategoryAndIncludesGoalItem() {
        WxColl favorite = new WxColl();
        favorite.setFoodId(1L);
        favorites.add(favorite);
        RecommendPage<WxFood> page = service.recommendFoodsForYou("user", 1, 6);
        assertEquals(6, page.getRows().size());
        List<WxFood> firstBatch = page.getRows().subList(0, 3);
        long staples = firstBatch.stream().filter(food -> "1".equals(food.getFoodType())).count();
        assertTrue("single batch should contain at most 2 staples", staples <= 2);
        assertTrue("first batch should include protein or vegetable",
            firstBatch.stream().anyMatch(food -> Arrays.asList("2", "3", "4", "6", "7", "8").contains(food.getFoodType())));
    }

    @Test
    public void coldStartForYouIsAlsoDiversifiedAndGoalAware() {
        RecommendPage<WxFood> page = service.recommendFoodsForYou("nobody", 1, 6);
        assertEquals(6, page.getRows().size());
        assertFalse(page.isPersonalized());
        List<WxFood> firstBatch = page.getRows().subList(0, 3);
        long staples = firstBatch.stream().filter(food -> "1".equals(food.getFoodType())).count();
        assertTrue("cold start should not stack staples", staples <= 2);
        assertTrue("cold start should include protein or vegetable",
            firstBatch.stream().anyMatch(food -> Arrays.asList("2", "3", "4", "6", "7", "8").contains(food.getFoodType())));
    }

    private static WxFood food(Long id, String type, Long kcal, Long protein, Long fat,
                               Long carb, Long fiber, String tags) {
        WxFood food = new WxFood();
        food.setFoodId(id);
        food.setFoodType(type);
        food.setFoodNl(kcal);
        food.setFoodDbz(protein);
        food.setFoodZf(fat);
        food.setFoodTs(carb);
        food.setFoodQw(fiber);
        food.setHealthTags(tags);
        return food;
    }

    private void inject(String name, Object dependency) throws Exception {
        Field field = WxRecommendServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, dependency);
    }
}
