package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.RecommendPage;
import com.ruoyi.jkys.domain.WxFood;

/**
 * 饮食推荐Service接口
 * 
 * @author sac
 */
public interface IWxRecommendService {
    
    /**
     * 基于用户收藏和饮食记录的协同过滤推荐
     * 
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐食物列表
     */
    List<WxFood> recommendFoodsByCollaborativeFiltering(String userId, int limit);
    
    /**
     * 基于食物特征的内容推荐
     * 
     * @param foodId 食物ID
     * @param limit 推荐数量
     * @return 推荐食物列表
     */
    List<WxFood> recommendSimilarFoods(Long foodId, int limit);

    /**
     * 用户食物推荐（协同过滤优先，冷启动按目标健康标签 + 低热量 + 类别多样性）
     */
    RecommendPage<WxFood> recommendFoodsForYou(String userNk, int pageNum, int pageSize);
} 