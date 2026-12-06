package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.WxFood;

/**
 * 食物信息Service接口
 * 
 * @author sac
 * @date 2024-01-28
 */
public interface IWxFoodService 
{
    /**
     * 查询食物信息
     * 
     * @param foodId 食物信息主键
     * @return 食物信息
     */
    public WxFood selectWxFoodByFoodId(Long foodId);

    /**
     * 查询食物信息列表
     * 
     * @param wxFood 食物信息
     * @return 食物信息集合
     */
    public List<WxFood> selectWxFoodList(WxFood wxFood);

    /**
     * 新增食物信息
     * 
     * @param wxFood 食物信息
     * @return 结果
     */
    public int insertWxFood(WxFood wxFood);

    /**
     * 修改食物信息
     * 
     * @param wxFood 食物信息
     * @return 结果
     */
    public int updateWxFood(WxFood wxFood);

    /**
     * 批量删除食物信息
     * 
     * @param foodIds 需要删除的食物信息主键集合
     * @return 结果
     */
    public int deleteWxFoodByFoodIds(Long[] foodIds);

    /**
     * 删除食物信息信息
     * 
     * @param foodId 食物信息主键
     * @return 结果
     */
    public int deleteWxFoodByFoodId(Long foodId);
}
