package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 评论信息对象 wx_comment
 * 
 * @author sac
 * @date 2024-12-09
 */
public class WxComment extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 评价ID */
    @Excel(name = "评价ID")
    private Long pjId;

    /** 帖子ID */
    @Excel(name = "帖子ID")
    private Long postId;

    /** 评价人名 */
    @Excel(name = "评价人名")
    private String pjPerson;

    /** 评价人头像 */
    @Excel(name = "评价人头像")
    private String pjPTx;

    /** 评价内容 */
    @Excel(name = "评价内容")
    private String pjContent;

    public void setPjId(Long pjId) 
    {
        this.pjId = pjId;
    }

    public Long getPjId() 
    {
        return pjId;
    }
    public void setPostId(Long postId) 
    {
        this.postId = postId;
    }

    public Long getPostId() 
    {
        return postId;
    }
    public void setPjPerson(String pjPerson) 
    {
        this.pjPerson = pjPerson;
    }

    public String getPjPerson() 
    {
        return pjPerson;
    }
    public void setPjPTx(String pjPTx) 
    {
        this.pjPTx = pjPTx;
    }

    public String getPjPTx() 
    {
        return pjPTx;
    }
    public void setPjContent(String pjContent) 
    {
        this.pjContent = pjContent;
    }

    public String getPjContent() 
    {
        return pjContent;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("pjId", getPjId())
            .append("postId", getPostId())
            .append("pjPerson", getPjPerson())
            .append("pjPTx", getPjPTx())
            .append("pjContent", getPjContent())
            .append("createTime", getCreateTime())
            .toString();
    }
}
