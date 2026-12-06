package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxAnswerMapper;
import com.ruoyi.jkys.domain.WxAnswer;
import com.ruoyi.jkys.service.IWxAnswerService;

/**
 * 题库信息Service业务层处理
 * 
 * @author sac
 * @date 2024-02-03
 */
@Service
public class WxAnswerServiceImpl implements IWxAnswerService 
{
    @Autowired
    private WxAnswerMapper wxAnswerMapper;

    /**
     * 查询题库信息
     * 
     * @param answerId 题库信息主键
     * @return 题库信息
     */
    @Override
    public WxAnswer selectWxAnswerByAnswerId(Long answerId)
    {
        return wxAnswerMapper.selectWxAnswerByAnswerId(answerId);
    }

    /**
     * 查询题库信息列表
     * 
     * @param wxAnswer 题库信息
     * @return 题库信息
     */
    @Override
    public List<WxAnswer> selectWxAnswerList(WxAnswer wxAnswer)
    {
        return wxAnswerMapper.selectWxAnswerList(wxAnswer);
    }

    /**
     * 新增题库信息
     * 
     * @param wxAnswer 题库信息
     * @return 结果
     */
    @Override
    public int insertWxAnswer(WxAnswer wxAnswer)
    {
        wxAnswer.setCreateTime(DateUtils.getNowDate());
        return wxAnswerMapper.insertWxAnswer(wxAnswer);
    }

    /**
     * 修改题库信息
     * 
     * @param wxAnswer 题库信息
     * @return 结果
     */
    @Override
    public int updateWxAnswer(WxAnswer wxAnswer)
    {
        return wxAnswerMapper.updateWxAnswer(wxAnswer);
    }

    /**
     * 批量删除题库信息
     * 
     * @param answerIds 需要删除的题库信息主键
     * @return 结果
     */
    @Override
    public int deleteWxAnswerByAnswerIds(Long[] answerIds)
    {
        return wxAnswerMapper.deleteWxAnswerByAnswerIds(answerIds);
    }

    /**
     * 删除题库信息信息
     * 
     * @param answerId 题库信息主键
     * @return 结果
     */
    @Override
    public int deleteWxAnswerByAnswerId(Long answerId)
    {
        return wxAnswerMapper.deleteWxAnswerByAnswerId(answerId);
    }
}
