package com.ruoyi.jkys.mapper;

import java.util.List;
import com.ruoyi.jkys.domain.WxFood;

/**
 * 食物信息Mapper接口
 * 
 * @author sac
 * @date 2024-01-28
 */
public interface WxFoodMapper 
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
     * 删除食物信息
     * 
     * @param foodId 食物信息主键
     * @return 结果
     */
    public int deleteWxFoodByFoodId(Long foodId);

    /**
     * 批量删除食物信息
     * 
     * @param foodIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWxFoodByFoodIds(Long[] foodIds);
}
