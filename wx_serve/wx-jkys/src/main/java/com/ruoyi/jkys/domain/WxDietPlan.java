package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 饮食计划对象 wx_diet_plan
 * 
 * @author sac
 * @date 2025-01-08
 */
public class WxDietPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID")
    private Long id;

    /** 记录人 */
    @Excel(name = "记录人")
    private String nickName;

    /** 餐次类型 */
    @Excel(name = "餐次类型")
    private String mealType;

    /** 食物清单 */
    @Excel(name = "食物清单")
    private String foodList;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }
    public void setNickName(String nickName) 
    {
        this.nickName = nickName;
    }

    public String getNickName() 
    {
        return nickName;
    }
    public void setMealType(String mealType) 
    {
        this.mealType = mealType;
    }

    public String getMealType() 
    {
        return mealType;
    }
    public void setFoodList(String foodList) 
    {
        this.foodList = foodList;
    }

    public String getFoodList() 
    {
        return foodList;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("nickName", getNickName())
            .append("mealType", getMealType())
            .append("foodList", getFoodList())
            .append("createTime", getCreateTime())
            .toString();
    }
}
