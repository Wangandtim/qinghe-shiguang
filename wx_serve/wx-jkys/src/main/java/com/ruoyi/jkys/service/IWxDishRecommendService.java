package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.RecommendPage;
import com.ruoyi.jkys.domain.WxDish;

/**
 * 菜品推荐Service接口
 */
public interface IWxDishRecommendService
{
    List<WxDish> recommendSimilarDishes(Long dishId, String userNk, int limit);

    RecommendPage<WxDish> recommendDishesForYou(String userNk, int pageNum, int pageSize);
}
