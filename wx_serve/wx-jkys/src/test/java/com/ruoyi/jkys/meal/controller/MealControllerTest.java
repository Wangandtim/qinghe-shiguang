package com.ruoyi.jkys.meal.controller;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.jkys.meal.domain.MealPlanResponse;
import com.ruoyi.jkys.meal.domain.MealSlot;
import com.ruoyi.jkys.meal.domain.MealTargets;
import com.ruoyi.jkys.meal.service.IMealPlanService;
import org.junit.Before;
import org.junit.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MealControllerTest
{
    private final MealController controller = new MealController();
    private final MealPlanResponse plan = plan();
    private final MealSlot meal = meal();

    @Before
    public void setup() throws Exception
    {
        IMealPlanService service = (IMealPlanService) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{IMealPlanService.class},
                (proxy, method, args) -> {
                    if ("daily".equals(method.getName())) {
                        return plan;
                    }
                    if ("swap".equals(method.getName())) {
                        if ("夜宵".equals(args[2])) {
                            throw new IllegalArgumentException("餐次需为早餐/午餐/晚餐");
                        }
                        return meal;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        Field field = MealController.class.getDeclaredField("mealPlanService");
        field.setAccessible(true);
        field.set(controller, service);
    }

    @Test
    public void routesAreExposedUnderMealApi() throws Exception
    {
        assertEquals("/wxapi/meal", MealController.class.getAnnotation(RequestMapping.class).value()[0]);
        assertEquals("/daily", MealController.class.getMethod("daily", String.class, String.class, String.class)
                .getAnnotation(GetMapping.class).value()[0]);
        assertEquals("/swap", MealController.class.getMethod("swap", String.class, String.class, String.class,
                        String.class, String.class, String.class, String.class)
                .getAnnotation(GetMapping.class).value()[0]);
    }

    @Test
    public void dailyReturnsPlan()
    {
        AjaxResult result = controller.daily("青禾餐单测试", "2026-11-04", "");
        assertEquals(200, result.get("code"));
        assertNotNull(result.get("data"));
        assertTrue(result.get("data") instanceof MealPlanResponse);
    }

    @Test
    public void swapReturnsSingleMeal()
    {
        AjaxResult result = controller.swap("青禾餐单测试", "2026-11-04", "午餐", "", "11,12", "", "");
        assertEquals(200, result.get("code"));
        assertTrue(result.get("data") instanceof MealSlot);
    }

    @Test
    public void invalidMealTypeReturnsBadRequest()
    {
        AjaxResult result = controller.swap("青禾餐单测试", "2026-11-04", "夜宵", "", "", "", "");
        assertEquals(400, result.get("code"));
    }

    private static MealPlanResponse plan()
    {
        MealPlanResponse response = new MealPlanResponse();
        response.setProfileComplete(true);
        response.setTargets(new MealTargets(2370, 72, 71, 361, 30));
        return response;
    }

    private static MealSlot meal()
    {
        MealSlot slot = new MealSlot();
        slot.setMealType("午餐");
        slot.setLabel("午餐");
        slot.setTargetKcal(950);
        return slot;
    }
}
