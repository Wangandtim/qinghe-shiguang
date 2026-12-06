package com.ruoyi.jkys.mapper;

import java.util.List;
import com.ruoyi.jkys.domain.WxTj;

/**
 * 饮食推荐Mapper接口
 * 
 * @author sac
 * @date 2024-02-03
 */
public interface WxTjMapper 
{
    /**
     * 查询饮食推荐
     * 
     * @param foodId 饮食推荐主键
     * @return 饮食推荐
     */
    public WxTj selectWxTjByFoodId(Long foodId);

    /**
     * 查询饮食推荐列表
     * 
     * @param wxTj 饮食推荐
     * @return 饮食推荐集合
     */
    public List<WxTj> selectWxTjList(WxTj wxTj);

    /**
     * 新增饮食推荐
     * 
     * @param wxTj 饮食推荐
     * @return 结果
     */
    public int insertWxTj(WxTj wxTj);

    /**
     * 修改饮食推荐
     * 
     * @param wxTj 饮食推荐
     * @return 结果
     */
    public int updateWxTj(WxTj wxTj);

    /**
     * 删除饮食推荐
     * 
     * @param foodId 饮食推荐主键
     * @return 结果
     */
    public int deleteWxTjByFoodId(Long foodId);

    /**
     * 批量删除饮食推荐
     * 
     * @param foodIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWxTjByFoodIds(Long[] foodIds);
}
