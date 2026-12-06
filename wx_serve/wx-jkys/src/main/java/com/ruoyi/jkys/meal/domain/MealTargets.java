package com.ruoyi.jkys.meal.domain;

/**
 * 每日或单餐营养目标。
 */
public class MealTargets
{
    private Integer kcal;
    private Integer protein;
    private Integer fat;
    private Integer carb;
    private Integer fiber;

    public MealTargets()
    {
    }

    public MealTargets(Integer kcal, Integer protein, Integer fat, Integer carb, Integer fiber)
    {
        this.kcal = kcal;
        this.protein = protein;
        this.fat = fat;
        this.carb = carb;
        this.fiber = fiber;
    }

    public Integer getKcal()
    {
        return kcal;
    }

    public void setKcal(Integer kcal)
    {
        this.kcal = kcal;
    }

    public Integer getProtein()
    {
        return protein;
    }

    public void setProtein(Integer protein)
    {
        this.protein = protein;
    }

    public Integer getFat()
    {
        return fat;
    }

    public void setFat(Integer fat)
    {
        this.fat = fat;
    }

    public Integer getCarb()
    {
        return carb;
    }

    public void setCarb(Integer carb)
    {
        this.carb = carb;
    }

    public Integer getFiber()
    {
        return fiber;
    }

    public void setFiber(Integer fiber)
    {
        this.fiber = fiber;
    }
}
