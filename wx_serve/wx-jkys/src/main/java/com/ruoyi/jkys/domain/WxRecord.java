package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 饮食记录对象 wx_record
 * 
 * @author sac
 * @date 2024-02-02
 */
public class WxRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID")
    private Long recordId;

    /** 食物主键 */
    @Excel(name = "食物主键")
    private Long foodId;

    /** 食物图片 */
    @Excel(name = "食物图片")
    private String foodPic;

    /** 食物名称 */
    @Excel(name = "食物名称")
    private String foodName;

    /** 食物能量 */
    @Excel(name = "食物能量")
    private String foodNl;

    /** 食物重量 */
    @Excel(name = "食物重量")
    private String foodZl;

    /** 蛋白质/每100g */
    @Excel(name = "蛋白质/每100g")
    private Integer foodDbz;

    /** 脂肪/每100g */
    @Excel(name = "脂肪/每100g")
    private Integer foodZf;

    /** 碳水化合物/每100g */
    @Excel(name = "碳水化合物/每100g")
    private Integer foodTs;

    /** 膳食纤维/每100g */
    @Excel(name = "膳食纤维/每100g")
    private Integer foodQw;

    /** GI/每100g */
    @Excel(name = "GI/每100g")
    private Integer foodGi;

    /** GL/每100g */
    @Excel(name = "GL/每100g")
    private Integer foodGl;

    /** 食物分类 */
    @Excel(name = "食物分类")
    private String foodType;

    /** 食谱分类 */
    @Excel(name = "食谱分类")
    private String foodSpType;

    /** 推荐分类 */
    @Excel(name = "推荐分类")
    private String foodTjType;

    /** 记录人 */
    @Excel(name = "记录人")
    private String pr;

    public void setRecordId(Long recordId) 
    {
        this.recordId = recordId;
    }

    public Long getRecordId() 
    {
        return recordId;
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
    public void setFoodZl(String foodZl) 
    {
        this.foodZl = foodZl;
    }

    public String getFoodZl() 
    {
        return foodZl;
    }
    public void setFoodDbz(Integer foodDbz) 
    {
        this.foodDbz = foodDbz;
    }

    public Integer getFoodDbz() 
    {
        return foodDbz;
    }
    public void setFoodZf(Integer foodZf) 
    {
        this.foodZf = foodZf;
    }

    public Integer getFoodZf() 
    {
        return foodZf;
    }
    public void setFoodTs(Integer foodTs) 
    {
        this.foodTs = foodTs;
    }

    public Integer getFoodTs() 
    {
        return foodTs;
    }
    public void setFoodQw(Integer foodQw) 
    {
        this.foodQw = foodQw;
    }

    public Integer getFoodQw() 
    {
        return foodQw;
    }
    public void setFoodGi(Integer foodGi) 
    {
        this.foodGi = foodGi;
    }

    public Integer getFoodGi() 
    {
        return foodGi;
    }
    public void setFoodGl(Integer foodGl) 
    {
        this.foodGl = foodGl;
    }

    public Integer getFoodGl() 
    {
        return foodGl;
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
            .append("recordId", getRecordId())
            .append("foodId", getFoodId())
            .append("foodPic", getFoodPic())
            .append("foodName", getFoodName())
            .append("foodNl", getFoodNl())
            .append("foodZl", getFoodZl())
            .append("foodDbz", getFoodDbz())
            .append("foodZf", getFoodZf())
            .append("foodTs", getFoodTs())
            .append("foodQw", getFoodQw())
            .append("foodGi", getFoodGi())
            .append("foodGl", getFoodGl())
            .append("foodType", getFoodType())
            .append("foodSpType", getFoodSpType())
            .append("foodTjType", getFoodTjType())
            .append("pr", getPr())
            .append("createTime", getCreateTime())
            .toString();
    }
}
