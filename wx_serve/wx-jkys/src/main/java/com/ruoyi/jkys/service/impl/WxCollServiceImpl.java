package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxCollMapper;
import com.ruoyi.jkys.domain.WxColl;
import com.ruoyi.jkys.service.IWxCollService;

/**
 * 用户收藏Service业务层处理
 * 
 * @author sac
 * @date 2024-02-02
 */
@Service
public class WxCollServiceImpl implements IWxCollService 
{
    @Autowired
    private WxCollMapper wxCollMapper;

    /**
     * 查询用户收藏
     * 
     * @param collId 用户收藏主键
     * @return 用户收藏
     */
    @Override
    public WxColl selectWxCollByCollId(Long collId)
    {
        return wxCollMapper.selectWxCollByCollId(collId);
    }

    /**
     * 查询用户收藏列表
     * 
     * @param wxColl 用户收藏
     * @return 用户收藏
     */
    @Override
    public List<WxColl> selectWxCollList(WxColl wxColl)
    {
        return wxCollMapper.selectWxCollList(wxColl);
    }

    /**
     * 新增用户收藏
     * 
     * @param wxColl 用户收藏
     * @return 结果
     */
    @Override
    public int insertWxColl(WxColl wxColl)
    {
        wxColl.setCreateTime(DateUtils.getNowDate());
        return wxCollMapper.insertWxColl(wxColl);
    }

    /**
     * 修改用户收藏
     * 
     * @param wxColl 用户收藏
     * @return 结果
     */
    @Override
    public int updateWxColl(WxColl wxColl)
    {
        return wxCollMapper.updateWxColl(wxColl);
    }

    /**
     * 批量删除用户收藏
     * 
     * @param collIds 需要删除的用户收藏主键
     * @return 结果
     */
    @Override
    public int deleteWxCollByCollIds(Long[] collIds)
    {
        return wxCollMapper.deleteWxCollByCollIds(collIds);
    }

    /**
     * 删除用户收藏信息
     * 
     * @param collId 用户收藏主键
     * @return 结果
     */
    @Override
    public int deleteWxCollByCollId(Long collId)
    {
        return wxCollMapper.deleteWxCollByCollId(collId);
    }
}
