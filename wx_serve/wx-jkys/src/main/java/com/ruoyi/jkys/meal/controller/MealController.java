package com.ruoyi.jkys.meal.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.jkys.auth.WxUserContext;
import com.ruoyi.jkys.meal.service.IMealPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 每日三餐接口。
 */
@RestController
@RequestMapping("/wxapi/meal")
public class MealController extends BaseController
{
    @Autowired
    private IMealPlanService mealPlanService;

    @GetMapping("/daily")
    public AjaxResult daily(@RequestParam(value = "userNk", defaultValue = "") String userNk,
                            @RequestParam(value = "date", defaultValue = "") String date,
                            @RequestParam(value = "nonce", defaultValue = "") String nonce)
    {
        userNk = WxUserContext.nickNameOr(userNk);
        try
        {
            return success(mealPlanService.daily(userNk, date, nonce));
        }
        catch (IllegalArgumentException ex)
        {
            return AjaxResult.error(400, ex.getMessage());
        }
    }

    @GetMapping("/swap")
    public AjaxResult swap(@RequestParam(value = "userNk", defaultValue = "") String userNk,
                           @RequestParam(value = "date", defaultValue = "") String date,
                           @RequestParam(value = "mealType", defaultValue = "") String mealType,
                           @RequestParam(value = "nonce", defaultValue = "") String nonce,
                           @RequestParam(value = "excludeDishIds", defaultValue = "") String excludeDishIds,
                           @RequestParam(value = "keepDishIds", defaultValue = "") String keepDishIds,
                           @RequestParam(value = "keepPortions", defaultValue = "") String keepPortions)
    {
        userNk = WxUserContext.nickNameOr(userNk);
        try
        {
            return success(mealPlanService.swap(userNk, date, mealType, nonce,
                    excludeDishIds, keepDishIds, keepPortions));
        }
        catch (IllegalArgumentException ex)
        {
            return AjaxResult.error(400, ex.getMessage());
        }
    }
}
