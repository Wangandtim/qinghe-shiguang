package com.ruoyi.jkys.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.jkys.domain.WxFood;
import com.ruoyi.jkys.service.IWxRecommendService;

/**
 * 饮食推荐Controller
 *
 * @author sac
 */
@RestController
@RequestMapping("/wxapi/recommend")
public class WxRecommendController extends BaseController {

    @Autowired
    private IWxRecommendService wxRecommendService;

    /**
     * 获取基于协同过滤推荐算法的食物推荐
     */
    @GetMapping("/collaborative/{userId}")
    public AjaxResult getCollaborativeRecommendations(
            @PathVariable("userId") String userId,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<WxFood> recommendations = wxRecommendService.recommendFoodsByCollaborativeFiltering(userId, limit);
        return success(recommendations);
    }

    /**
     * 获取相似食物推荐
     */
    @GetMapping("/similar/{foodId}")
    public AjaxResult getSimilarFoods(
            @PathVariable("foodId") Long foodId,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<WxFood> recommendations = wxRecommendService.recommendSimilarFoods(foodId, limit);
        return success(recommendations);
    }
}
