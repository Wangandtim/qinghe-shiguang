package com.ruoyi.jkys.mapper;

import java.util.List;
import com.ruoyi.jkys.domain.WxAnswer;

/**
 * 题库信息Mapper接口
 * 
 * @author sac
 * @date 2024-02-03
 */
public interface WxAnswerMapper 
{
    /**
     * 查询题库信息
     * 
     * @param answerId 题库信息主键
     * @return 题库信息
     */
    public WxAnswer selectWxAnswerByAnswerId(Long answerId);

    /**
     * 查询题库信息列表
     * 
     * @param wxAnswer 题库信息
     * @return 题库信息集合
     */
    public List<WxAnswer> selectWxAnswerList(WxAnswer wxAnswer);

    /**
     * 新增题库信息
     * 
     * @param wxAnswer 题库信息
     * @return 结果
     */
    public int insertWxAnswer(WxAnswer wxAnswer);

    /**
     * 修改题库信息
     * 
     * @param wxAnswer 题库信息
     * @return 结果
     */
    public int updateWxAnswer(WxAnswer wxAnswer);

    /**
     * 删除题库信息
     * 
     * @param answerId 题库信息主键
     * @return 结果
     */
    public int deleteWxAnswerByAnswerId(Long answerId);

    /**
     * 批量删除题库信息
     * 
     * @param answerIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWxAnswerByAnswerIds(Long[] answerIds);
}
