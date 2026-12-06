package com.ruoyi.jkys.meal.domain;

/**
 * 单餐实际营养合计。
 */
public class MealActual
{
    private Integer kcal;
    private Double protein;
    private Double fat;
    private Double carb;
    private Double fiber;

    public MealActual()
    {
    }

    public MealActual(Integer kcal, Double protein, Double fat, Double carb, Double fiber)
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
}
