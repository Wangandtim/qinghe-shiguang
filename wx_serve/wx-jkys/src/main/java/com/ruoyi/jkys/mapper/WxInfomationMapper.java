package com.ruoyi.jkys.mapper;

import java.util.List;
import com.ruoyi.jkys.domain.WxInfomation;

/**
 * 资讯记录Mapper接口
 * 
 * @author sac
 * @date 2024-01-28
 */
public interface WxInfomationMapper 
{
    /**
     * 查询资讯记录
     * 
     * @param recordId 资讯记录主键
     * @return 资讯记录
     */
    public WxInfomation selectWxInfomationByRecordId(Long recordId);

    /**
     * 查询资讯记录列表
     * 
     * @param wxInfomation 资讯记录
     * @return 资讯记录集合
     */
    public List<WxInfomation> selectWxInfomationList(WxInfomation wxInfomation);

    /**
     * 新增资讯记录
     * 
     * @param wxInfomation 资讯记录
     * @return 结果
     */
    public int insertWxInfomation(WxInfomation wxInfomation);

    /**
     * 修改资讯记录
     * 
     * @param wxInfomation 资讯记录
     * @return 结果
     */
    public int updateWxInfomation(WxInfomation wxInfomation);

    /**
     * 删除资讯记录
     * 
     * @param recordId 资讯记录主键
     * @return 结果
     */
    public int deleteWxInfomationByRecordId(Long recordId);

    /**
     * 批量删除资讯记录
     * 
     * @param recordIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWxInfomationByRecordIds(Long[] recordIds);
}
