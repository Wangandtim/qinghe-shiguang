package com.ruoyi.jkys.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 菜品信息对象 wx_dish
 *
 * @author sac
 * @date 2026-11-03
 */
public class WxDish extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 菜品ID */
    @Excel(name = "菜品ID")
    private Long dishId;

    /** 菜品名称 */
    @Excel(name = "菜品名称")
    private String dishName;

    /** 英文名 */
    @Excel(name = "英文名")
    private String dishEn;

    /** 餐次 */
    @Excel(name = "餐次")
    private String mealType;

    /** 烹饪方式 */
    @Excel(name = "烹饪方式")
    private String cookingMethod;

    /** 菜品图片 */
    @Excel(name = "菜品图片")
    private String dishPic;

    /** 热量 千卡/100克 */
    @Excel(name = "热量 千卡/100克")
    private Long dishNl;

    /** 蛋白质 克/100克 */
    @Excel(name = "蛋白质 克/100克")
    private BigDecimal dishDbz;

    /** 脂肪 克/100克 */
    @Excel(name = "脂肪 克/100克")
    private BigDecimal dishZf;

    /** 碳水化合物 克/100克 */
    @Excel(name = "碳水化合物 克/100克")
    private BigDecimal dishTs;

    /** 膳食纤维 克/100克 */
    @Excel(name = "膳食纤维 克/100克")
    private BigDecimal dishQw;

    /** 健康标签 */
    @Excel(name = "健康标签")
    private String dishTags;

    /** 示例配方 */
    @Excel(name = "示例配方")
    private String dishIngredients;

    /** 整份热量 */
    @Excel(name = "整份热量")
    private BigDecimal dishTotalKcal;

    /** 成品估算重量（克） */
    @Excel(name = "成品估算重量")
    private BigDecimal dishWeight;

    /** 名称模糊查询别名（不参与持久化） */
    private String name;

    /** 烹饪方式查询别名（不参与持久化） */
    private String cooking;

    public void setDishId(Long dishId)
    {
        this.dishId = dishId;
    }

    public Long getDishId()
    {
        return dishId;
    }

    public void setDishName(String dishName)
    {
        this.dishName = dishName;
    }

    public String getDishName()
    {
        return dishName;
    }
    public void setDishEn(String dishEn)
    {
        this.dishEn = dishEn;
    }

    public String getDishEn()
    {
        return dishEn;
    }
    public void setMealType(String mealType)
    {
        this.mealType = mealType;
    }

    public String getMealType()
    {
        return mealType;
    }
    public void setCookingMethod(String cookingMethod)
    {
        this.cookingMethod = cookingMethod;
    }

    public String getCookingMethod()
    {
        return cookingMethod;
    }
    public void setDishPic(String dishPic)
    {
        this.dishPic = dishPic;
    }

    public String getDishPic()
    {
        return dishPic;
    }
    public void setDishNl(Long dishNl)
    {
        this.dishNl = dishNl;
    }

    public Long getDishNl()
    {
        return dishNl;
    }
    public void setDishDbz(BigDecimal dishDbz)
    {
        this.dishDbz = dishDbz;
    }

    public BigDecimal getDishDbz()
    {
        return dishDbz;
    }
    public void setDishZf(BigDecimal dishZf)
    {
        this.dishZf = dishZf;
    }

    public BigDecimal getDishZf()
    {
        return dishZf;
    }
    public void setDishTs(BigDecimal dishTs)
    {
        this.dishTs = dishTs;
    }

    public BigDecimal getDishTs()
    {
        return dishTs;
    }
    public void setDishQw(BigDecimal dishQw)
    {
        this.dishQw = dishQw;
    }

    public BigDecimal getDishQw()
    {
        return dishQw;
    }
    public void setDishTags(String dishTags)
    {
        this.dishTags = dishTags;
    }

    public String getDishTags()
    {
        return dishTags;
    }
    public void setDishIngredients(String dishIngredients)
    {
        this.dishIngredients = dishIngredients;
    }

    public String getDishIngredients()
    {
        return dishIngredients;
    }
    public void setDishTotalKcal(BigDecimal dishTotalKcal)
    {
        this.dishTotalKcal = dishTotalKcal;
    }

    public BigDecimal getDishTotalKcal()
    {
        return dishTotalKcal;
    }
    public void setDishWeight(BigDecimal dishWeight)
    {
        this.dishWeight = dishWeight;
    }

    public BigDecimal getDishWeight()
    {
        return dishWeight;
    }
    public void setName(String name)
    {
        this.name = name;
    }

    public String getName()
    {
        return name;
    }
    public void setCooking(String cooking)
    {
        this.cooking = cooking;
    }

    public String getCooking()
    {
        return cooking;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("dishId", getDishId())
            .append("dishName", getDishName())
            .append("dishEn", getDishEn())
            .append("mealType", getMealType())
            .append("cookingMethod", getCookingMethod())
            .append("dishPic", getDishPic())
            .append("dishNl", getDishNl())
            .append("dishDbz", getDishDbz())
            .append("dishZf", getDishZf())
            .append("dishTs", getDishTs())
            .append("dishQw", getDishQw())
            .append("dishTags", getDishTags())
            .append("dishIngredients", getDishIngredients())
            .append("dishTotalKcal", getDishTotalKcal())
            .append("dishWeight", getDishWeight())
            .append("createTime", getCreateTime())
            .toString();
    }
}
