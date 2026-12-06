package com.ruoyi.jkys.mapper;

import java.util.List;
import com.ruoyi.jkys.domain.WxDish;

/**
 * 菜品信息Mapper接口
 *
 * @author sac
 * @date 2026-11-03
 */
public interface WxDishMapper
{
    /**
     * 查询菜品信息
     *
     * @param dishId 菜品信息主键
     * @return 菜品信息
     */
    public WxDish selectWxDishByDishId(Long dishId);

    /**
     * 查询菜品信息列表
     *
     * @param wxDish 菜品信息
     * @return 菜品信息集合
     */
    public List<WxDish> selectWxDishList(WxDish wxDish);

    /**
     * 新增菜品信息
     *
     * @param wxDish 菜品信息
     * @return 结果
     */
    public int insertWxDish(WxDish wxDish);

    /**
     * 修改菜品信息
     *
     * @param wxDish 菜品信息
     * @return 结果
     */
    public int updateWxDish(WxDish wxDish);

    /**
     * 删除菜品信息
     *
     * @param dishId 菜品信息主键
     * @return 结果
     */
    public int deleteWxDishByDishId(Long dishId);

    /**
     * 批量删除菜品信息
     *
     * @param dishIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWxDishByDishIds(Long[] dishIds);
}
