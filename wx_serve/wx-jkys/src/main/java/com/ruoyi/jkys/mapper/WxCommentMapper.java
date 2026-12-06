package com.ruoyi.jkys.mapper;

import java.util.List;
import com.ruoyi.jkys.domain.WxComment;

/**
 * 评论信息Mapper接口
 * 
 * @author sac
 * @date 2024-12-09
 */
public interface WxCommentMapper 
{
    /**
     * 查询评论信息
     * 
     * @param pjId 评论信息主键
     * @return 评论信息
     */
    public WxComment selectWxCommentByPjId(Long pjId);

    /**
     * 查询评论信息列表
     * 
     * @param wxComment 评论信息
     * @return 评论信息集合
     */
    public List<WxComment> selectWxCommentList(WxComment wxComment);

    /**
     * 新增评论信息
     * 
     * @param wxComment 评论信息
     * @return 结果
     */
    public int insertWxComment(WxComment wxComment);

    /**
     * 修改评论信息
     * 
     * @param wxComment 评论信息
     * @return 结果
     */
    public int updateWxComment(WxComment wxComment);

    /**
     * 删除评论信息
     * 
     * @param pjId 评论信息主键
     * @return 结果
     */
    public int deleteWxCommentByPjId(Long pjId);

    /**
     * 批量删除评论信息
     * 
     * @param pjIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWxCommentByPjIds(Long[] pjIds);
}
