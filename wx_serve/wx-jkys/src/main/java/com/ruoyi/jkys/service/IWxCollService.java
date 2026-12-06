package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.WxColl;

/**
 * 用户收藏Service接口
 * 
 * @author sac
 * @date 2024-02-02
 */
public interface IWxCollService 
{
    /**
     * 查询用户收藏
     * 
     * @param collId 用户收藏主键
     * @return 用户收藏
     */
    public WxColl selectWxCollByCollId(Long collId);

    /**
     * 查询用户收藏列表
     * 
     * @param wxColl 用户收藏
     * @return 用户收藏集合
     */
    public List<WxColl> selectWxCollList(WxColl wxColl);

    /**
     * 新增用户收藏
     * 
     * @param wxColl 用户收藏
     * @return 结果
     */
    public int insertWxColl(WxColl wxColl);

    /**
     * 修改用户收藏
     * 
     * @param wxColl 用户收藏
     * @return 结果
     */
    public int updateWxColl(WxColl wxColl);

    /**
     * 批量删除用户收藏
     * 
     * @param collIds 需要删除的用户收藏主键集合
     * @return 结果
     */
    public int deleteWxCollByCollIds(Long[] collIds);

    /**
     * 删除用户收藏信息
     * 
     * @param collId 用户收藏主键
     * @return 结果
     */
    public int deleteWxCollByCollId(Long collId);
}
