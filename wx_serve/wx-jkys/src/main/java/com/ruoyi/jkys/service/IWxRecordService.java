package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.WxRecord;

/**
 * 饮食记录Service接口
 * 
 * @author sac
 * @date 2024-02-02
 */
public interface IWxRecordService 
{
    /**
     * 查询饮食记录
     * 
     * @param recordId 饮食记录主键
     * @return 饮食记录
     */
    public WxRecord selectWxRecordByRecordId(Long recordId);

    /**
     * 查询饮食记录列表
     * 
     * @param wxRecord 饮食记录
     * @return 饮食记录集合
     */
    public List<WxRecord> selectWxRecordList(WxRecord wxRecord);

    /**
     * 新增饮食记录
     * 
     * @param wxRecord 饮食记录
     * @return 结果
     */
    public int insertWxRecord(WxRecord wxRecord);

    /**
     * 修改饮食记录
     * 
     * @param wxRecord 饮食记录
     * @return 结果
     */
    public int updateWxRecord(WxRecord wxRecord);

    /**
     * 批量删除饮食记录
     * 
     * @param recordIds 需要删除的饮食记录主键集合
     * @return 结果
     */
    public int deleteWxRecordByRecordIds(Long[] recordIds);

    /**
     * 删除饮食记录信息
     * 
     * @param recordId 饮食记录主键
     * @return 结果
     */
    public int deleteWxRecordByRecordId(Long recordId);
}
