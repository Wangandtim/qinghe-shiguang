package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 饮食推荐对象 wx_tj
 * 
 * @author sac
 * @date 2024-02-03
 */
public class WxTj extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 食物ID */
    @Excel(name = "食物ID")
    private Long foodId;

    /** 食物图片 */
    @Excel(name = "食物图片")
    private String foodPic;

    /** 食物名字 */
    @Excel(name = "食物名字")
    private String foodName;

    /** 食物能量/每100g */
    @Excel(name = "食物能量/每100g")
    private Long foodNl;

    /** 推荐热量 */
    @Excel(name = "推荐热量")
    private String foodYl;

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
    public void setFoodNl(Long foodNl) 
    {
        this.foodNl = foodNl;
    }

    public Long getFoodNl() 
    {
        return foodNl;
    }
    public void setFoodYl(String foodYl) 
    {
        this.foodYl = foodYl;
    }

    public String getFoodYl() 
    {
        return foodYl;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("foodId", getFoodId())
            .append("foodPic", getFoodPic())
            .append("foodName", getFoodName())
            .append("foodNl", getFoodNl())
            .append("foodYl", getFoodYl())
            .append("createTime", getCreateTime())
            .toString();
    }
}
