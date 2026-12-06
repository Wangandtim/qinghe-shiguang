package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxCommentMapper;
import com.ruoyi.jkys.domain.WxComment;
import com.ruoyi.jkys.service.IWxCommentService;

/**
 * 评论信息Service业务层处理
 * 
 * @author sac
 * @date 2024-12-09
 */
@Service
public class WxCommentServiceImpl implements IWxCommentService 
{
    @Autowired
    private WxCommentMapper wxCommentMapper;

    /**
     * 查询评论信息
     * 
     * @param pjId 评论信息主键
     * @return 评论信息
     */
    @Override
    public WxComment selectWxCommentByPjId(Long pjId)
    {
        return wxCommentMapper.selectWxCommentByPjId(pjId);
    }

    /**
     * 查询评论信息列表
     * 
     * @param wxComment 评论信息
     * @return 评论信息
     */
    @Override
    public List<WxComment> selectWxCommentList(WxComment wxComment)
    {
        return wxCommentMapper.selectWxCommentList(wxComment);
    }

    /**
     * 新增评论信息
     * 
     * @param wxComment 评论信息
     * @return 结果
     */
    @Override
    public int insertWxComment(WxComment wxComment)
    {
        wxComment.setCreateTime(DateUtils.getNowDate());
        return wxCommentMapper.insertWxComment(wxComment);
    }

    /**
     * 修改评论信息
     * 
     * @param wxComment 评论信息
     * @return 结果
     */
    @Override
    public int updateWxComment(WxComment wxComment)
    {
        return wxCommentMapper.updateWxComment(wxComment);
    }

    /**
     * 批量删除评论信息
     * 
     * @param pjIds 需要删除的评论信息主键
     * @return 结果
     */
    @Override
    public int deleteWxCommentByPjIds(Long[] pjIds)
    {
        return wxCommentMapper.deleteWxCommentByPjIds(pjIds);
    }

    /**
     * 删除评论信息信息
     * 
     * @param pjId 评论信息主键
     * @return 结果
     */
    @Override
    public int deleteWxCommentByPjId(Long pjId)
    {
        return wxCommentMapper.deleteWxCommentByPjId(pjId);
    }
}
