package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.WxDietPlan;

/**
 * 饮食计划Service接口
 * 
 * @author sac
 * @date 2025-01-08
 */
public interface IWxDietPlanService 
{
    /**
     * 查询饮食计划
     * 
     * @param id 饮食计划主键
     * @return 饮食计划
     */
    public WxDietPlan selectWxDietPlanById(Long id);

    /**
     * 查询饮食计划列表
     * 
     * @param wxDietPlan 饮食计划
     * @return 饮食计划集合
     */
    public List<WxDietPlan> selectWxDietPlanList(WxDietPlan wxDietPlan);

    /**
     * 新增饮食计划
     * 
     * @param wxDietPlan 饮食计划
     * @return 结果
     */
    public int insertWxDietPlan(WxDietPlan wxDietPlan);

    /**
     * 修改饮食计划
     * 
     * @param wxDietPlan 饮食计划
     * @return 结果
     */
    public int updateWxDietPlan(WxDietPlan wxDietPlan);

    /**
     * 批量删除饮食计划
     * 
     * @param ids 需要删除的饮食计划主键集合
     * @return 结果
     */
    public int deleteWxDietPlanByIds(Long[] ids);

    /**
     * 删除饮食计划信息
     * 
     * @param id 饮食计划主键
     * @return 结果
     */
    public int deleteWxDietPlanById(Long id);
}
