package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxDietPlanMapper;
import com.ruoyi.jkys.domain.WxDietPlan;
import com.ruoyi.jkys.service.IWxDietPlanService;

/**
 * 饮食计划Service业务层处理
 *
 * @author sac
 * @date 2025-01-08
 */
@Service
public class WxDietPlanServiceImpl implements IWxDietPlanService
{
    @Autowired
    private WxDietPlanMapper wxDietPlanMapper;

    /**
     * 查询饮食计划
     *
     * @param id 饮食计划主键
     * @return 饮食计划
     */
    @Override
    public WxDietPlan selectWxDietPlanById(Long id)
    {
        return wxDietPlanMapper.selectWxDietPlanById(id);
    }

    /**
     * 查询饮食计划列表
     *
     * @param wxDietPlan 饮食计划
     * @return 饮食计划
     */
    @Override
    public List<WxDietPlan> selectWxDietPlanList(WxDietPlan wxDietPlan)
    {
        return wxDietPlanMapper.selectWxDietPlanList(wxDietPlan);
    }

    /**
     * 新增饮食计划
     *
     * @param wxDietPlan 饮食计划
     * @return 结果
     */
    @Override
    public int insertWxDietPlan(WxDietPlan wxDietPlan)
    {
        return wxDietPlanMapper.insertWxDietPlan(wxDietPlan);
    }

    /**
     * 修改饮食计划
     *
     * @param wxDietPlan 饮食计划
     * @return 结果
     */
    @Override
    public int updateWxDietPlan(WxDietPlan wxDietPlan)
    {
        return wxDietPlanMapper.updateWxDietPlan(wxDietPlan);
    }

    /**
     * 批量删除饮食计划
     *
     * @param ids 需要删除的饮食计划主键
     * @return 结果
     */
    @Override
    public int deleteWxDietPlanByIds(Long[] ids)
    {
        return wxDietPlanMapper.deleteWxDietPlanByIds(ids);
    }

    /**
     * 删除饮食计划信息
     *
     * @param id 饮食计划主键
     * @return 结果
     */
    @Override
    public int deleteWxDietPlanById(Long id)
    {
        return wxDietPlanMapper.deleteWxDietPlanById(id);
    }
}
