package com.ruoyi.jkys.meal.domain;

import java.util.List;

/**
 * 单个餐次。
 */
public class MealSlot
{
    private String mealType;
    private String label;
    private String time;
    private Integer targetKcal;
    private MealTargets target;
    private List<MealDish> dishes;
    private MealActual actual;
    private String note;

    public String getMealType()
    {
        return mealType;
    }

    public void setMealType(String mealType)
    {
        this.mealType = mealType;
    }

    public String getLabel()
    {
        return label;
    }

    public void setLabel(String label)
    {
        this.label = label;
    }

    public String getTime()
    {
        return time;
    }

    public void setTime(String time)
    {
        this.time = time;
    }

    public Integer getTargetKcal()
    {
        return targetKcal;
    }

    public void setTargetKcal(Integer targetKcal)
    {
        this.targetKcal = targetKcal;
    }

    public MealTargets getTarget()
    {
        return target;
    }

    public void setTarget(MealTargets target)
    {
        this.target = target;
    }

    public List<MealDish> getDishes()
    {
        return dishes;
    }

    public void setDishes(List<MealDish> dishes)
    {
        this.dishes = dishes;
    }

    public MealActual getActual()
    {
        return actual;
    }

    public void setActual(MealActual actual)
    {
        this.actual = actual;
    }

    public String getNote()
    {
        return note;
    }

    public void setNote(String note)
    {
        this.note = note;
    }
}
