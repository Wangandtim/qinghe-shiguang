package com.ruoyi.jkys.meal.domain;

/**
 * 单道推荐菜品。
 */
public class MealDish
{
    private Long dishId;
    private String name;
    private String pic;
    private Double grams;
    private Double portion;
    private Integer kcal;
    private Double protein;
    private Double fat;
    private Double carb;
    private Double fiber;
    private String roleLabel;
    private String sourceMealType;

    public Long getDishId()
    {
        return dishId;
    }

    public void setDishId(Long dishId)
    {
        this.dishId = dishId;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getPic()
    {
        return pic;
    }

    public void setPic(String pic)
    {
        this.pic = pic;
    }

    public Double getGrams()
    {
        return grams;
    }

    public void setGrams(Double grams)
    {
        this.grams = grams;
    }

    public Double getPortion()
    {
        return portion;
    }

    public void setPortion(Double portion)
    {
        this.portion = portion;
    }

    public Integer getKcal()
    {
        return kcal;
    }

    public void setKcal(Integer kcal)
    {
        this.kcal = kcal;
    }

    public Double getProtein()
    {
        return protein;
    }

    public void setProtein(Double protein)
    {
        this.protein = protein;
    }

    public Double getFat()
    {
        return fat;
    }

    public void setFat(Double fat)
    {
        this.fat = fat;
    }

    public Double getCarb()
    {
        return carb;
    }

    public void setCarb(Double carb)
    {
        this.carb = carb;
    }

    public Double getFiber()
    {
        return fiber;
    }

    public void setFiber(Double fiber)
    {
        this.fiber = fiber;
    }

    public String getRoleLabel()
    {
        return roleLabel;
    }

    public void setRoleLabel(String roleLabel)
    {
        this.roleLabel = roleLabel;
    }

    public String getSourceMealType()
    {
        return sourceMealType;
    }

    public void setSourceMealType(String sourceMealType)
    {
        this.sourceMealType = sourceMealType;
    }
}
