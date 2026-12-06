package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 用户收藏对象 wx_coll
 * 
 * @author sac
 * @date 2024-02-02
 */
public class WxColl extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID")
    private Long collId;

    /** 食物主键 */
    @Excel(name = "食物主键")
    private Long foodId;

    /** 食物照片 */
    @Excel(name = "食物照片")
    private String foodPic;

    /** 食物名字 */
    @Excel(name = "食物名字")
    private String foodName;

    /** 食物能量 */
    @Excel(name = "食物能量")
    private String foodNl;

    /** 收藏人 */
    @Excel(name = "收藏人")
    private String pr;

    public void setCollId(Long collId) 
    {
        this.collId = collId;
    }

    public Long getCollId() 
    {
        return collId;
    }
    public void setFoodId(Long foodId) 
    {
        this.foodId = foodId;
    }

    public Long getFoodId() 
    {
        return foodId;
    }
    public void setFoodPic(String foodPic) 
    {
        this.foodPic = foodPic;
    }

    public String getFoodPic() 
    {
        return foodPic;
    }
    public void setFoodName(String foodName) 
    {
        this.foodName = foodName;
    }

    public String getFoodName() 
    {
        return foodName;
    }
    public void setFoodNl(String foodNl) 
    {
        this.foodNl = foodNl;
    }

    public String getFoodNl() 
    {
        return foodNl;
    }
    public void setPr(String pr) 
    {
        this.pr = pr;
    }

    public String getPr() 
    {
        return pr;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("collId", getCollId())
            .append("foodId", getFoodId())
            .append("foodPic", getFoodPic())
            .append("foodName", getFoodName())
            .append("foodNl", getFoodNl())
            .append("pr", getPr())
            .append("createTime", getCreateTime())
            .toString();
    }
}
