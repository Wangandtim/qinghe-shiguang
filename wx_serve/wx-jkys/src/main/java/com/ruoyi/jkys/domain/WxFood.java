package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 食物信息对象 wx_food
 * 
 * @author sac
 * @date 2024-01-28
 */
public class WxFood extends BaseEntity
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

    /** 蛋白质/每100g */
    @Excel(name = "蛋白质/每100g")
    private Long foodDbz;

    /** 脂肪/每100g */
    @Excel(name = "脂肪/每100g")
    private Long foodZf;

    /** 碳水化合物/每100g */
    @Excel(name = "碳水化合物/每100g")
    private Long foodTs;

    /** 膳食纤维/每100g */
    @Excel(name = "膳食纤维/每100g")
    private Long foodQw;

    /** GI/每100g */
    @Excel(name = "GI/每100g")
    private Long foodGi;

    /** GL/每100g */
    @Excel(name = "GL/每100g")
    private Long foodGl;

    /** 资料来源 */
    @Excel(name = "资料来源")
    private String foodZl;

    /** 食物分类 */
    @Excel(name = "食物分类")
    private String foodType;

    /** 食谱分类 */
    @Excel(name = "食谱分类")
    private String foodSpType;

    /** 推荐分类 */
    @Excel(name = "推荐分类")
    private String foodTjType;

    /** 健康标签 */
    @Excel(name = "健康标签")
    private String healthTags;

    /** 健康标签查询条件（不参与持久化） */
    private String healthTag;

    /** 最小热量查询条件（不参与持久化） */
    private Long minNl;

    /** 最大热量查询条件（不参与持久化） */
    private Long maxNl;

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
    public void setFoodDbz(Long foodDbz) 
    {
        this.foodDbz = foodDbz;
    }

    public Long getFoodDbz() 
    {
        return foodDbz;
    }
    public void setFoodZf(Long foodZf) 
    {
        this.foodZf = foodZf;
    }

    public Long getFoodZf() 
    {
        return foodZf;
    }
    public void setFoodTs(Long foodTs) 
    {
        this.foodTs = foodTs;
    }

    public Long getFoodTs() 
    {
        return foodTs;
    }
    public void setFoodQw(Long foodQw) 
    {
        this.foodQw = foodQw;
    }

    public Long getFoodQw() 
    {
        return foodQw;
    }
    public void setFoodGi(Long foodGi) 
    {
        this.foodGi = foodGi;
    }

    public Long getFoodGi() 
    {
        return foodGi;
    }
    public void setFoodGl(Long foodGl) 
    {
        this.foodGl = foodGl;
    }

    public Long getFoodGl() 
    {
        return foodGl;
    }
    public void setFoodZl(String foodZl) 
    {
        this.foodZl = foodZl;
    }

    public String getFoodZl() 
    {
        return foodZl;
    }
    public void setFoodType(String foodType) 
    {
        this.foodType = foodType;
    }

    public String getFoodType() 
    {
        return foodType;
    }
    public void setFoodSpType(String foodSpType) 
    {
        this.foodSpType = foodSpType;
    }

    public String getFoodSpType() 
    {
        return foodSpType;
    }
    public void setFoodTjType(String foodTjType) 
    {
        this.foodTjType = foodTjType;
    }

    public String getFoodTjType() 
    {
        return foodTjType;
    }
    public void setHealthTags(String healthTags) 
    {
        this.healthTags = healthTags;
    }

    public String getHealthTags() 
    {
        return healthTags;
    }
    public void setHealthTag(String healthTag) 
    {
        this.healthTag = healthTag;
    }

    public String getHealthTag() 
    {
        return healthTag;
    }

    public void setMinNl(Long minNl)
    {
        this.minNl = minNl;
    }

    public Long getMinNl()
    {
        return minNl;
    }

    public void setMaxNl(Long maxNl)
    {
        this.maxNl = maxNl;
    }

    public Long getMaxNl()
    {
        return maxNl;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("foodId", getFoodId())
            .append("foodPic", getFoodPic())
            .append("foodName", getFoodName())
            .append("foodNl", getFoodNl())
            .append("foodDbz", getFoodDbz())
            .append("foodZf", getFoodZf())
            .append("foodTs", getFoodTs())
            .append("foodQw", getFoodQw())
            .append("foodGi", getFoodGi())
            .append("foodGl", getFoodGl())
            .append("foodZl", getFoodZl())
            .append("foodType", getFoodType())
            .append("foodSpType", getFoodSpType())
            .append("foodTjType", getFoodTjType())
            .append("healthTags", getHealthTags())
            .append("createTime", getCreateTime())
            .toString();
    }
}
