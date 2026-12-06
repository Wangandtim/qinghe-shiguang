package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxDishMapper;
import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.service.IWxDishService;

/**
 * 菜品信息Service业务层处理
 *
 * @author sac
 * @date 2026-11-03
 */
@Service
public class WxDishServiceImpl implements IWxDishService
{
    @Autowired
    private WxDishMapper wxDishMapper;

    /**
     * 查询菜品信息
     *
     * @param dishId 菜品信息主键
     * @return 菜品信息
     */
    @Override
    public WxDish selectWxDishByDishId(Long dishId)
    {
        return wxDishMapper.selectWxDishByDishId(dishId);
    }

    /**
     * 查询菜品信息列表
     *
     * @param wxDish 菜品信息
     * @return 菜品信息
     */
    @Override
    public List<WxDish> selectWxDishList(WxDish wxDish)
    {
        return wxDishMapper.selectWxDishList(wxDish);
    }

    /**
     * 新增菜品信息
     *
     * @param wxDish 菜品信息
     * @return 结果
     */
    @Override
    public int insertWxDish(WxDish wxDish)
    {
        wxDish.setCreateTime(DateUtils.getNowDate());
        return wxDishMapper.insertWxDish(wxDish);
    }

    /**
     * 修改菜品信息
     *
     * @param wxDish 菜品信息
     * @return 结果
     */
    @Override
    public int updateWxDish(WxDish wxDish)
    {
        return wxDishMapper.updateWxDish(wxDish);
    }

    /**
     * 批量删除菜品信息
     *
     * @param dishIds 需要删除的菜品信息主键
     * @return 结果
     */
    @Override
    public int deleteWxDishByDishIds(Long[] dishIds)
    {
        return wxDishMapper.deleteWxDishByDishIds(dishIds);
    }

    /**
     * 删除菜品信息信息
     *
     * @param dishId 菜品信息主键
     * @return 结果
     */
    @Override
    public int deleteWxDishByDishId(Long dishId)
    {
        return wxDishMapper.deleteWxDishByDishId(dishId);
    }
}
