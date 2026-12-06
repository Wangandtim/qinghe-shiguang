package com.ruoyi.jkys.meal.service;

import com.ruoyi.jkys.meal.domain.MealPlanResponse;
import com.ruoyi.jkys.meal.domain.MealSlot;

/**
 * 每日三餐服务。
 */
public interface IMealPlanService
{
    MealPlanResponse daily(String userNk, String date, String nonce);

    MealSlot swap(String userNk, String date, String mealType, String nonce,
                  String excludeDishIds, String keepDishIds, String keepPortions);
}
