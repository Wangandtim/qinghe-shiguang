package com.ruoyi.jkys.service.impl;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import com.ruoyi.jkys.domain.RecommendPage;
import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.domain.WxUserinfo;
import com.ruoyi.jkys.service.IWxDishService;
import com.ruoyi.jkys.service.IWxUserLikeService;
import com.ruoyi.jkys.service.IWxUserinfoService;
import static org.junit.Assert.*;

public class WxDishRecommendServiceImplTest {
    private final WxDishRecommendServiceImpl service = new WxDishRecommendServiceImpl();
    private final List<WxDish> dishes = new ArrayList<>();
    private final Set<Long> liked = new HashSet<>();
    private final WxUserinfo userinfo = new WxUserinfo();

    @Before
    public void setup() throws Exception {
        dishes.addAll(Arrays.asList(
            dish(1L, "午餐", "炒", "低脂,高蛋白", "鸡胸肉80g、西兰花100g", 120, 20, 4, 8, 3),
            dish(2L, "午餐", "炒", "低脂,高蛋白", "鸡胸肉80g、西兰花100g", 118, 21, 4, 7, 3),
            dish(3L, "午餐", "炒", "低脂,高蛋白", "鸡胸肉80g、西兰花100g", 119, 20, 4, 8, 3),
            dish(4L, "早餐", "煮", "高蛋白", "鸡蛋50g、牛奶200g", 150, 12, 8, 10, 0),
            dish(5L, "加餐", "烤", "低热量", "苹果150g", 52, 1, 1, 14, 2)
        ));
        userinfo.setFitnessGoal("lose");
        inject("wxDishService", Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{IWxDishService.class}, (proxy, method, args) -> {
                if ("selectWxDishList".equals(method.getName())) return dishes;
                if ("selectWxDishByDishId".equals(method.getName())) {
                    return dishes.stream().filter(item -> item.getDishId().equals(args[0])).findFirst().orElse(null);
                }
                throw new UnsupportedOperationException(method.getName());
            }));
        inject("wxUserLikeService", Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{IWxUserLikeService.class}, (proxy, method, args) -> {
                if ("selectLikedIds".equals(method.getName())) return new ArrayList<>(liked);
                throw new UnsupportedOperationException(method.getName());
            }));
        inject("wxUserinfoService", Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{IWxUserinfoService.class}, (proxy, method, args) -> {
                if ("selectWxUserinfoByUserNk".equals(method.getName())) return userinfo;
                throw new UnsupportedOperationException(method.getName());
            }));
    }

    @Test
    public void similarDishesExcludeSelfAndLikedAndSortByScore() {
        liked.add(2L);
        List<WxDish> result = service.recommendSimilarDishes(1L, "user", 10);
        assertFalse(result.isEmpty());
        assertTrue(result.stream().noneMatch(dish -> dish.getDishId().equals(1L)));
        assertTrue(result.stream().noneMatch(dish -> dish.getDishId().equals(2L)));
        assertEquals(Long.valueOf(3), result.get(0).getDishId());
    }

    @Test
    public void similarDishLimitAndMissingIdAreSafe() {
        assertTrue(service.recommendSimilarDishes(99L, "user", 6).isEmpty());
        assertEquals(1, service.recommendSimilarDishes(1L, "user", 1).size());
        assertTrue(service.recommendSimilarDishes(null, "user", 6).isEmpty());
        assertTrue(service.recommendSimilarDishes(1L, "user", 0).isEmpty());
    }

    @Test
    public void personalizedForYouUsesLikedSeedsAndStableOrder() {
        liked.add(1L);
        RecommendPage<WxDish> first = service.recommendDishesForYou("user", 1, 10);
        assertEquals(4, first.getTotal());
        assertTrue(first.getRows().stream().noneMatch(dish -> dish.getDishId().equals(1L)));
        assertEquals(Long.valueOf(3), first.getRows().get(0).getDishId());
        RecommendPage<WxDish> second = service.recommendDishesForYou("user", 1, 10);
        assertEquals(first.getRows().get(0).getDishId(), second.getRows().get(0).getDishId());
    }

    @Test
    public void coldStartUsesGoalTagsAndIsDiversified() {
        RecommendPage<WxDish> page = service.recommendDishesForYou("user", 1, 2);
        assertEquals(5, page.getTotal());
        assertEquals(2, page.getRows().size());
        RecommendPage<WxDish> page2 = service.recommendDishesForYou("user", 2, 2);
        assertEquals(2, page2.getRows().size());
        List<WxDish> all = new ArrayList<>(page.getRows());
        all.addAll(page2.getRows());
        assertTrue(all.stream().anyMatch(dish ->
            dish.getDishTags() != null && dish.getDishTags().contains("低热量")));
        Set<Long> ids = new HashSet<>();
        page.getRows().forEach(dish -> ids.add(dish.getDishId()));
        page2.getRows().forEach(dish -> ids.add(dish.getDishId()));
        assertEquals(4, ids.size());
    }

    @Test
    public void personalizedForYouCapsSameMealAndIncludesProteinOrVeg() {
        liked.add(1L);
        RecommendPage<WxDish> page = service.recommendDishesForYou("user", 1, 3);
        assertEquals(3, page.getRows().size());
        long lunch = page.getRows().stream().filter(dish -> "午餐".equals(dish.getMealType())).count();
        assertTrue("single batch should contain at most 2 lunch dishes", lunch <= 2);
        assertTrue("first batch should include protein or vegetable",
            page.getRows().stream().anyMatch(dish ->
                (dish.getDishTags() != null && dish.getDishTags().contains("高蛋白"))
                    || (dish.getDishIngredients() != null
                        && (dish.getDishIngredients().contains("鸡")
                            || dish.getDishIngredients().contains("蛋")
                            || dish.getDishIngredients().contains("奶")))));
    }

    @Test
    public void forYouPaginationIsStableAndBounded() {
        RecommendPage<WxDish> page = service.recommendDishesForYou("user", 2, 2);
        assertEquals(5, page.getTotal());
        assertEquals(2, page.getRows().size());
        assertTrue(service.recommendDishesForYou("user", 0, 0).getRows().size() >= 1);
        assertTrue(service.recommendDishesForYou("user", 99, 10).getRows().isEmpty());
    }

    private static WxDish dish(Long id, String meal, String cooking, String tags,
                               String ingredients, long kcal, double protein, double fat,
                               double carb, double fiber) {
        WxDish dish = new WxDish();
        dish.setDishId(id);
        dish.setMealType(meal);
        dish.setCookingMethod(cooking);
        dish.setDishTags(tags);
        dish.setDishIngredients(ingredients);
        dish.setDishNl(kcal);
        dish.setDishDbz(BigDecimal.valueOf(protein));
        dish.setDishZf(BigDecimal.valueOf(fat));
        dish.setDishTs(BigDecimal.valueOf(carb));
        dish.setDishQw(BigDecimal.valueOf(fiber));
        return dish;
    }

    private void inject(String name, Object dependency) throws Exception {
        Field field = WxDishRecommendServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, dependency);
    }
}
