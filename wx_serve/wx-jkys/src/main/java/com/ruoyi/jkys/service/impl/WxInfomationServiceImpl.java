package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxInfomationMapper;
import com.ruoyi.jkys.domain.WxInfomation;
import com.ruoyi.jkys.service.IWxInfomationService;

/**
 * 资讯记录Service业务层处理
 * 
 * @author sac
 * @date 2024-01-28
 */
@Service
public class WxInfomationServiceImpl implements IWxInfomationService 
{
    @Autowired
    private WxInfomationMapper wxInfomationMapper;

    /**
     * 查询资讯记录
     * 
     * @param recordId 资讯记录主键
     * @return 资讯记录
     */
    @Override
    public WxInfomation selectWxInfomationByRecordId(Long recordId)
    {
        return wxInfomationMapper.selectWxInfomationByRecordId(recordId);
    }

    /**
     * 查询资讯记录列表
     * 
     * @param wxInfomation 资讯记录
     * @return 资讯记录
     */
    @Override
    public List<WxInfomation> selectWxInfomationList(WxInfomation wxInfomation)
    {
        return wxInfomationMapper.selectWxInfomationList(wxInfomation);
    }

    /**
     * 新增资讯记录
     * 
     * @param wxInfomation 资讯记录
     * @return 结果
     */
    @Override
    public int insertWxInfomation(WxInfomation wxInfomation)
    {
        wxInfomation.setCreateTime(DateUtils.getNowDate());
        return wxInfomationMapper.insertWxInfomation(wxInfomation);
    }

    /**
     * 修改资讯记录
     * 
     * @param wxInfomation 资讯记录
     * @return 结果
     */
    @Override
    public int updateWxInfomation(WxInfomation wxInfomation)
    {
        return wxInfomationMapper.updateWxInfomation(wxInfomation);
    }

    /**
     * 批量删除资讯记录
     * 
     * @param recordIds 需要删除的资讯记录主键
     * @return 结果
     */
    @Override
    public int deleteWxInfomationByRecordIds(Long[] recordIds)
    {
        return wxInfomationMapper.deleteWxInfomationByRecordIds(recordIds);
    }

    /**
     * 删除资讯记录信息
     * 
     * @param recordId 资讯记录主键
     * @return 结果
     */
    @Override
    public int deleteWxInfomationByRecordId(Long recordId)
    {
        return wxInfomationMapper.deleteWxInfomationByRecordId(recordId);
    }
}
