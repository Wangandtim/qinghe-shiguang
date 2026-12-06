package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxForumPostMapper;
import com.ruoyi.jkys.domain.WxForumPost;
import com.ruoyi.jkys.service.IWxForumPostService;

/**
 * 帖子信息Service业务层处理
 * 
 * @author sac
 * @date 2024-12-09
 */
@Service
public class WxForumPostServiceImpl implements IWxForumPostService 
{
    @Autowired
    private WxForumPostMapper wxForumPostMapper;

    /**
     * 查询帖子信息
     * 
     * @param infoId 帖子信息主键
     * @return 帖子信息
     */
    @Override
    public WxForumPost selectWxForumPostByInfoId(Long infoId)
    {
        return wxForumPostMapper.selectWxForumPostByInfoId(infoId);
    }

    /**
     * 查询帖子信息列表
     * 
     * @param wxForumPost 帖子信息
     * @return 帖子信息
     */
    @Override
    public List<WxForumPost> selectWxForumPostList(WxForumPost wxForumPost)
    {
        return wxForumPostMapper.selectWxForumPostList(wxForumPost);
    }

    /**
     * 新增帖子信息
     * 
     * @param wxForumPost 帖子信息
     * @return 结果
     */
    @Override
    public int insertWxForumPost(WxForumPost wxForumPost)
    {
        wxForumPost.setCreateTime(DateUtils.getNowDate());
        return wxForumPostMapper.insertWxForumPost(wxForumPost);
    }

    /**
     * 修改帖子信息
     * 
     * @param wxForumPost 帖子信息
     * @return 结果
     */
    @Override
    public int updateWxForumPost(WxForumPost wxForumPost)
    {
        return wxForumPostMapper.updateWxForumPost(wxForumPost);
    }

    /**
     * 批量删除帖子信息
     * 
     * @param infoIds 需要删除的帖子信息主键
     * @return 结果
     */
    @Override
    public int deleteWxForumPostByInfoIds(Long[] infoIds)
    {
        return wxForumPostMapper.deleteWxForumPostByInfoIds(infoIds);
    }

    /**
     * 删除帖子信息信息
     * 
     * @param infoId 帖子信息主键
     * @return 结果
     */
    @Override
    public int deleteWxForumPostByInfoId(Long infoId)
    {
        return wxForumPostMapper.deleteWxForumPostByInfoId(infoId);
    }
}
