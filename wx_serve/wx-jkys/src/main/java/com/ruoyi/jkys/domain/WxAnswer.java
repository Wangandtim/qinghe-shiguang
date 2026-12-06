package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 题库信息对象 wx_answer
 * 
 * @author sac
 * @date 2024-02-03
 */
public class WxAnswer extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID")
    private Long answerId;

    /** 题目信息 */
    @Excel(name = "题目信息")
    private String answerTg;

    /** 选项A */
    @Excel(name = "选项A")
    private String answerA;

    /** 选项B */
    @Excel(name = "选项B")
    private String answerB;

    /** 选择C */
    @Excel(name = "选择C")
    private String answerC;

    /** 选项D */
    @Excel(name = "选项D")
    private String answerD;

    /** 正确选项 */
    @Excel(name = "正确选项")
    private String answerRight;

    /** 答案解析 */
    @Excel(name = "答案解析")
    private String answerJs;

    public void setAnswerId(Long answerId) 
    {
        this.answerId = answerId;
    }

    public Long getAnswerId() 
    {
        return answerId;
    }
    public void setAnswerTg(String answerTg) 
    {
        this.answerTg = answerTg;
    }

    public String getAnswerTg() 
    {
        return answerTg;
    }
    public void setAnswerA(String answerA) 
    {
        this.answerA = answerA;
    }

    public String getAnswerA() 
    {
        return answerA;
    }
    public void setAnswerB(String answerB) 
    {
        this.answerB = answerB;
    }

    public String getAnswerB() 
    {
        return answerB;
    }
    public void setAnswerC(String answerC) 
    {
        this.answerC = answerC;
    }

    public String getAnswerC() 
    {
        return answerC;
    }
    public void setAnswerD(String answerD) 
    {
        this.answerD = answerD;
    }

    public String getAnswerD() 
    {
        return answerD;
    }
    public void setAnswerRight(String answerRight) 
    {
        this.answerRight = answerRight;
    }

    public String getAnswerRight() 
    {
        return answerRight;
    }
    public void setAnswerJs(String answerJs) 
    {
        this.answerJs = answerJs;
    }

    public String getAnswerJs() 
    {
        return answerJs;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("answerId", getAnswerId())
            .append("answerTg", getAnswerTg())
            .append("answerA", getAnswerA())
            .append("answerB", getAnswerB())
            .append("answerC", getAnswerC())
            .append("answerD", getAnswerD())
            .append("answerRight", getAnswerRight())
            .append("answerJs", getAnswerJs())
            .append("createTime", getCreateTime())
            .toString();
    }
}
