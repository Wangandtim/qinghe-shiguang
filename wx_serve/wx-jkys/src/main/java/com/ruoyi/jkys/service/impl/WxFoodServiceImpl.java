package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxFoodMapper;
import com.ruoyi.jkys.domain.WxFood;
import com.ruoyi.jkys.service.IWxFoodService;

/**
 * 食物信息Service业务层处理
 * 
 * @author sac
 * @date 2024-01-28
 */
@Service
public class WxFoodServiceImpl implements IWxFoodService 
{
    @Autowired
    private WxFoodMapper wxFoodMapper;

    /**
     * 查询食物信息
     * 
     * @param foodId 食物信息主键
     * @return 食物信息
     */
    @Override
    public WxFood selectWxFoodByFoodId(Long foodId)
    {
        return wxFoodMapper.selectWxFoodByFoodId(foodId);
    }

    /**
     * 查询食物信息列表
     * 
     * @param wxFood 食物信息
     * @return 食物信息
     */
    @Override
    public List<WxFood> selectWxFoodList(WxFood wxFood)
    {
        return wxFoodMapper.selectWxFoodList(wxFood);
    }

    /**
     * 新增食物信息
     * 
     * @param wxFood 食物信息
     * @return 结果
     */
    @Override
    public int insertWxFood(WxFood wxFood)
    {
        wxFood.setCreateTime(DateUtils.getNowDate());
        return wxFoodMapper.insertWxFood(wxFood);
    }

    /**
     * 修改食物信息
     * 
     * @param wxFood 食物信息
     * @return 结果
     */
    @Override
    public int updateWxFood(WxFood wxFood)
    {
        return wxFoodMapper.updateWxFood(wxFood);
    }

    /**
     * 批量删除食物信息
     * 
     * @param foodIds 需要删除的食物信息主键
     * @return 结果
     */
    @Override
    public int deleteWxFoodByFoodIds(Long[] foodIds)
    {
        return wxFoodMapper.deleteWxFoodByFoodIds(foodIds);
    }

    /**
     * 删除食物信息信息
     * 
     * @param foodId 食物信息主键
     * @return 结果
     */
    @Override
    public int deleteWxFoodByFoodId(Long foodId)
    {
        return wxFoodMapper.deleteWxFoodByFoodId(foodId);
    }
}
