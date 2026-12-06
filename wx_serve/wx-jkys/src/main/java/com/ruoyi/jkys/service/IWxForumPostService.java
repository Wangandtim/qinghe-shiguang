package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.WxForumPost;

/**
 * 帖子信息Service接口
 * 
 * @author sac
 * @date 2024-12-09
 */
public interface IWxForumPostService 
{
    /**
     * 查询帖子信息
     * 
     * @param infoId 帖子信息主键
     * @return 帖子信息
     */
    public WxForumPost selectWxForumPostByInfoId(Long infoId);

    /**
     * 查询帖子信息列表
     * 
     * @param wxForumPost 帖子信息
     * @return 帖子信息集合
     */
    public List<WxForumPost> selectWxForumPostList(WxForumPost wxForumPost);

    /**
     * 新增帖子信息
     * 
     * @param wxForumPost 帖子信息
     * @return 结果
     */
    public int insertWxForumPost(WxForumPost wxForumPost);

    /**
     * 修改帖子信息
     * 
     * @param wxForumPost 帖子信息
     * @return 结果
     */
    public int updateWxForumPost(WxForumPost wxForumPost);

    /**
     * 批量删除帖子信息
     * 
     * @param infoIds 需要删除的帖子信息主键集合
     * @return 结果
     */
    public int deleteWxForumPostByInfoIds(Long[] infoIds);

    /**
     * 删除帖子信息信息
     * 
     * @param infoId 帖子信息主键
     * @return 结果
     */
    public int deleteWxForumPostByInfoId(Long infoId);
}
