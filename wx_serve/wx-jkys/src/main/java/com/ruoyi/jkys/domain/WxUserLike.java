package com.ruoyi.jkys.domain;

import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 用户喜欢/收藏对象 wx_user_like
 */
public class WxUserLike
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String userNk;
    private String itemType;
    private Long itemId;
    private Date createTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getUserNk()
    {
        return userNk;
    }

    public void setUserNk(String userNk)
    {
        this.userNk = userNk;
    }

    public String getItemType()
    {
        return itemType;
    }

    public void setItemType(String itemType)
    {
        this.itemType = itemType;
    }

    public Long getItemId()
    {
        return itemId;
    }

    public void setItemId(Long itemId)
    {
        this.itemId = itemId;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("userNk", getUserNk())
            .append("itemType", getItemType())
            .append("itemId", getItemId())
            .append("createTime", getCreateTime())
            .toString();
    }
}
