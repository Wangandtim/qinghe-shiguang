package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxRecordMapper;
import com.ruoyi.jkys.domain.WxRecord;
import com.ruoyi.jkys.service.IWxRecordService;

/**
 * 饮食记录Service业务层处理
 * 
 * @author sac
 * @date 2024-02-02
 */
@Service
public class WxRecordServiceImpl implements IWxRecordService 
{
    @Autowired
    private WxRecordMapper wxRecordMapper;

    /**
     * 查询饮食记录
     * 
     * @param recordId 饮食记录主键
     * @return 饮食记录
     */
    @Override
    public WxRecord selectWxRecordByRecordId(Long recordId)
    {
        return wxRecordMapper.selectWxRecordByRecordId(recordId);
    }

    /**
     * 查询饮食记录列表
     * 
     * @param wxRecord 饮食记录
     * @return 饮食记录
     */
    @Override
    public List<WxRecord> selectWxRecordList(WxRecord wxRecord)
    {
        return wxRecordMapper.selectWxRecordList(wxRecord);
    }

    /**
     * 新增饮食记录
     * 
     * @param wxRecord 饮食记录
     * @return 结果
     */
    @Override
    public int insertWxRecord(WxRecord wxRecord)
    {
        wxRecord.setCreateTime(DateUtils.getNowDate());
        return wxRecordMapper.insertWxRecord(wxRecord);
    }

    /**
     * 修改饮食记录
     * 
     * @param wxRecord 饮食记录
     * @return 结果
     */
    @Override
    public int updateWxRecord(WxRecord wxRecord)
    {
        return wxRecordMapper.updateWxRecord(wxRecord);
    }

    /**
     * 批量删除饮食记录
     * 
     * @param recordIds 需要删除的饮食记录主键
     * @return 结果
     */
    @Override
    public int deleteWxRecordByRecordIds(Long[] recordIds)
    {
        return wxRecordMapper.deleteWxRecordByRecordIds(recordIds);
    }

    /**
     * 删除饮食记录信息
     * 
     * @param recordId 饮食记录主键
     * @return 结果
     */
    @Override
    public int deleteWxRecordByRecordId(Long recordId)
    {
        return wxRecordMapper.deleteWxRecordByRecordId(recordId);
    }
}
