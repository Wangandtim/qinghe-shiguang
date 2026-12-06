package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 资讯记录对象 wx_infomation
 * 
 * @author sac
 * @date 2024-01-28
 */
public class WxInfomation extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID")
    private Long recordId;

    /** 资讯标题 */
    @Excel(name = "资讯标题")
    private String infoTitle;

    /** 资讯内容 */
    @Excel(name = "资讯内容")
    private String infoContent;

    /** 资讯图片 */
    @Excel(name = "资讯图片")
    private String infoImage;

    public void setRecordId(Long recordId) 
    {
        this.recordId = recordId;
    }

    public Long getRecordId() 
    {
        return recordId;
    }
    public void setInfoTitle(String infoTitle) 
    {
        this.infoTitle = infoTitle;
    }

    public String getInfoTitle() 
    {
        return infoTitle;
    }
    public void setInfoContent(String infoContent) 
    {
        this.infoContent = infoContent;
    }

    public String getInfoContent() 
    {
        return infoContent;
    }
    public void setInfoImage(String infoImage) 
    {
        this.infoImage = infoImage;
    }

    public String getInfoImage() 
    {
        return infoImage;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("recordId", getRecordId())
            .append("infoTitle", getInfoTitle())
            .append("infoContent", getInfoContent())
            .append("infoImage", getInfoImage())
            .append("createTime", getCreateTime())
            .toString();
    }
}
