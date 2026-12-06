package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxTjMapper;
import com.ruoyi.jkys.domain.WxTj;
import com.ruoyi.jkys.service.IWxTjService;

/**
 * 饮食推荐Service业务层处理
 * 
 * @author sac
 * @date 2024-02-03
 */
@Service
public class WxTjServiceImpl implements IWxTjService 
{
    @Autowired
    private WxTjMapper wxTjMapper;

    /**
     * 查询饮食推荐
     * 
     * @param foodId 饮食推荐主键
     * @return 饮食推荐
     */
    @Override
    public WxTj selectWxTjByFoodId(Long foodId)
    {
        return wxTjMapper.selectWxTjByFoodId(foodId);
    }

    /**
     * 查询饮食推荐列表
     * 
     * @param wxTj 饮食推荐
     * @return 饮食推荐
     */
    @Override
    public List<WxTj> selectWxTjList(WxTj wxTj)
    {
        return wxTjMapper.selectWxTjList(wxTj);
    }

    /**
     * 新增饮食推荐
     * 
     * @param wxTj 饮食推荐
     * @return 结果
     */
    @Override
    public int insertWxTj(WxTj wxTj)
    {
        wxTj.setCreateTime(DateUtils.getNowDate());
        return wxTjMapper.insertWxTj(wxTj);
    }

    /**
     * 修改饮食推荐
     * 
     * @param wxTj 饮食推荐
     * @return 结果
     */
    @Override
    public int updateWxTj(WxTj wxTj)
    {
        return wxTjMapper.updateWxTj(wxTj);
    }

    /**
     * 批量删除饮食推荐
     * 
     * @param foodIds 需要删除的饮食推荐主键
     * @return 结果
     */
    @Override
    public int deleteWxTjByFoodIds(Long[] foodIds)
    {
        return wxTjMapper.deleteWxTjByFoodIds(foodIds);
    }

    /**
     * 删除饮食推荐信息
     * 
     * @param foodId 饮食推荐主键
     * @return 结果
     */
    @Override
    public int deleteWxTjByFoodId(Long foodId)
    {
        return wxTjMapper.deleteWxTjByFoodId(foodId);
    }
}
