package com.ruoyi.jkys.service.impl;

import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.mapper.WxDishMapper;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class WxDishServiceImplTest {
    private final WxDishServiceImpl service = new WxDishServiceImpl();
    private final WxDish detail = dish(1L, "牛奶燕麦粥", "早餐", "炖");
    private final List<WxDish> dishes = Arrays.asList(detail, dish(2L, "小米粥", "早餐", "炖"));
    private WxDish queryArgument;
    private WxDish inserted;
    private int deleteByIdResult;
    private int deleteByIdsResult;

    @Before
    public void setup() throws Exception {
        WxDishMapper mapper = (WxDishMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{WxDishMapper.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "selectWxDishList":
                            queryArgument = (WxDish) args[0];
                            return dishes;
                        case "selectWxDishByDishId":
                            return Long.valueOf(1L).equals(args[0]) ? detail : null;
                        case "insertWxDish":
                            inserted = (WxDish) args[0];
                            return 1;
                        case "updateWxDish":
                            return 1;
                        case "deleteWxDishByDishId":
                            return deleteByIdResult;
                        case "deleteWxDishByDishIds":
                            return deleteByIdsResult;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        inject("wxDishMapper", mapper);
    }

    @Test
    public void listPassesFiltersToMapper() {
        WxDish query = new WxDish();
        query.setDishName("粥");
        query.setMealType("早餐");
        query.setCookingMethod("炖");
        List<WxDish> result = service.selectWxDishList(query);
        assertSame(query, queryArgument);
        assertEquals("粥", queryArgument.getDishName());
        assertEquals("早餐", queryArgument.getMealType());
        assertEquals("炖", queryArgument.getCookingMethod());
        assertEquals(2, result.size());
    }

    @Test
    public void detailReturnsNullWhenMissing() {
        assertNull(service.selectWxDishByDishId(99L));
        assertNotNull(service.selectWxDishByDishId(1L));
    }

    @Test
    public void insertDelegatesAndSetsCreateTime() {
        WxDish dish = dish(null, "南瓜粥", "早餐", "炖");
        assertEquals(1, service.insertWxDish(dish));
        assertSame(dish, inserted);
        assertNotNull(inserted.getCreateTime());
    }

    @Test
    public void updateAndDeleteDelegate() {
        WxDish dish = dish(1L, "牛奶燕麦粥", "早餐", "炖");
        assertEquals(1, service.updateWxDish(dish));

        deleteByIdResult = 1;
        assertEquals(1, service.deleteWxDishByDishId(1L));

        deleteByIdsResult = 2;
        assertEquals(2, service.deleteWxDishByDishIds(new Long[]{1L, 2L}));
    }

    private void inject(String name, Object dependency) throws Exception {
        Field field = WxDishServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, dependency);
    }

    private static WxDish dish(Long id, String name, String meal, String cooking) {
        WxDish dish = new WxDish();
        dish.setDishId(id);
        dish.setDishName(name);
        dish.setMealType(meal);
        dish.setCookingMethod(cooking);
        return dish;
    }
}
