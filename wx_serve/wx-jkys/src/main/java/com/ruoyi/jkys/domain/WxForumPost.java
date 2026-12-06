package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 帖子信息对象 wx_forum_post
 * 
 * @author sac
 * @date 2024-12-09
 */
public class WxForumPost extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 帖子ID */
    @Excel(name = "帖子ID")
    private Long infoId;

    /** 帖子内容 */
    @Excel(name = "帖子内容")
    private String infoContent;

    /** 帖子图片 */
    @Excel(name = "帖子图片")
    private String infoImage;

    /** 帖子发布人 */
    @Excel(name = "帖子发布人")
    private String infoFbr;

    /** 发布人头像 */
    @Excel(name = "发布人头像")
    private String infoPic;

    /** 审核状态 */
    @Excel(name = "审核状态")
    private String infoStatus;

    public void setInfoId(Long infoId) 
    {
        this.infoId = infoId;
    }

    public Long getInfoId() 
    {
        return infoId;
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
    public void setInfoFbr(String infoFbr) 
    {
        this.infoFbr = infoFbr;
    }

    public String getInfoFbr() 
    {
        return infoFbr;
    }
    public void setInfoPic(String infoPic) 
    {
        this.infoPic = infoPic;
    }

    public String getInfoPic() 
    {
        return infoPic;
    }
    public void setInfoStatus(String infoStatus) 
    {
        this.infoStatus = infoStatus;
    }

    public String getInfoStatus() 
    {
        return infoStatus;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("infoId", getInfoId())
            .append("infoContent", getInfoContent())
            .append("infoImage", getInfoImage())
            .append("infoFbr", getInfoFbr())
            .append("infoPic", getInfoPic())
            .append("infoStatus", getInfoStatus())
            .append("createTime", getCreateTime())
            .toString();
    }
}
