package com.ruoyi.jkys.service.impl;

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
import java.util.*;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class WxRecommendServiceImplTest {
    private final WxRecommendServiceImpl service = new WxRecommendServiceImpl();
    private final List<WxColl> favorites = new ArrayList<>();
    private final List<WxRecord> records = new ArrayList<>();
    private final WxUserinfo userinfo = new WxUserinfo();
    private final List<WxFood> foods = Arrays.asList(food(1L, "1", 10L), food(2L, "1", 12L), food(3L, "2", 70L));

    @Before
    public void setup() throws Exception {
        userinfo.setFitnessGoal("lose");
        inject("wxCollService", Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IWxCollService.class},
                (proxy, method, args) -> favorites));
        inject("wxRecordService", Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IWxRecordService.class},
                (proxy, method, args) -> records));
        inject("wxFoodService", Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IWxFoodService.class},
                (proxy, method, args) -> {
                    if ("selectWxFoodList".equals(method.getName())) return foods;
                    if ("selectWxFoodByFoodId".equals(method.getName())) {
                        return foods.stream().filter(food -> food.getFoodId().equals(args[0])).findFirst().orElse(null);
                    }
                    throw new UnsupportedOperationException(method.getName());
                }));
        inject("wxUserinfoService", Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IWxUserinfoService.class},
                (proxy, method, args) -> {
                    if ("selectWxUserinfoByUserNk".equals(method.getName())) return userinfo;
                    throw new UnsupportedOperationException(method.getName());
                }));
    }

    @Test
    public void recommendsUnseenFoodRankedBySimilarity() {
        WxColl favorite = new WxColl();
        favorite.setFoodId(1L);
        favorites.add(favorite);
        List<WxFood> result = service.recommendFoodsByCollaborativeFiltering("user", 10);
        assertEquals(2, result.size());
        assertEquals(Long.valueOf(2), result.get(0).getFoodId());
        assertEquals(Long.valueOf(3), result.get(1).getFoodId());
    }

    @Test
    public void respectsLimitAndExcludesRecordedFood() {
        WxRecord record = new WxRecord();
        record.setFoodId(1L);
        records.add(record);
        List<WxFood> result = service.recommendFoodsByCollaborativeFiltering("user", 1);
        assertEquals(1, result.size());
        assertEquals(Long.valueOf(2), result.get(0).getFoodId());
    }

    @Test
    public void emptyOrInvalidHistoryDoesNotRecommendAllUsersFood() {
        assertTrue(service.recommendFoodsByCollaborativeFiltering("user", 5).isEmpty());
        favorites.add(new WxColl());
        assertTrue(service.recommendFoodsByCollaborativeFiltering("user", 5).isEmpty());
        assertTrue(service.recommendFoodsByCollaborativeFiltering(" ", 5).isEmpty());
    }

    @Test
    public void nonPositiveLimitAndMissingFoodReturnEmptyResults() {
        assertTrue(service.recommendSimilarFoods(1L, -1).isEmpty());
        assertTrue(service.recommendSimilarFoods(99L, 5).isEmpty());
        assertTrue(service.recommendFoodsByCollaborativeFiltering("user", 0).isEmpty());
    }

    @Test
    public void foodForYouColdStartPaginatesAndKeepsOrderStable() {
        com.ruoyi.jkys.domain.RecommendPage<WxFood> first = service.recommendFoodsForYou("user", 1, 2);
        assertEquals(3, first.getTotal());
        assertEquals(2, first.getRows().size());
        com.ruoyi.jkys.domain.RecommendPage<WxFood> second = service.recommendFoodsForYou("user", 2, 2);
        assertEquals(1, second.getRows().size());
        Set<Long> ids = new HashSet<>();
        first.getRows().forEach(food -> ids.add(food.getFoodId()));
        second.getRows().forEach(food -> ids.add(food.getFoodId()));
        assertEquals(3, ids.size());
        assertEquals(first.getRows().get(0).getFoodId(),
                service.recommendFoodsForYou("user", 1, 2).getRows().get(0).getFoodId());
    }

    @Test
    public void foodForYouUsesHistoryAndExcludesIt() {
        WxColl favorite = new WxColl();
        favorite.setFoodId(1L);
        favorites.add(favorite);
        com.ruoyi.jkys.domain.RecommendPage<WxFood> page = service.recommendFoodsForYou("user", 1, 10);
        assertEquals(2, page.getTotal());
        assertTrue(page.getRows().stream().noneMatch(food -> food.getFoodId().equals(1L)));
        assertEquals(Long.valueOf(2), page.getRows().get(0).getFoodId());
    }

    private void inject(String name, Object dependency) throws Exception {
        Field field = WxRecommendServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, dependency);
    }

    private static WxFood food(Long id, String type, Long protein) {
        WxFood food = new WxFood();
        food.setFoodId(id);
        food.setFoodType(type);
        food.setFoodDbz(protein);
        return food;
    }
}
