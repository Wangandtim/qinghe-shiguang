package com.ruoyi.jkys.meal.domain;

import java.util.List;

/**
 * 今日三餐接口返回。
 */
public class MealPlanResponse
{
    private boolean profileComplete;
    private List<String> missingFields;
    private MealProfile profile;
    private MealTargets targets;
    private List<MealSlot> meals;
    private String note;

    public boolean isProfileComplete()
    {
        return profileComplete;
    }

    public void setProfileComplete(boolean profileComplete)
    {
        this.profileComplete = profileComplete;
    }

    public List<String> getMissingFields()
    {
        return missingFields;
    }

    public void setMissingFields(List<String> missingFields)
    {
        this.missingFields = missingFields;
    }

    public MealProfile getProfile()
    {
        return profile;
    }

    public void setProfile(MealProfile profile)
    {
        this.profile = profile;
    }

    public MealTargets getTargets()
    {
        return targets;
    }

    public void setTargets(MealTargets targets)
    {
        this.targets = targets;
    }

    public List<MealSlot> getMeals()
    {
        return meals;
    }

    public void setMeals(List<MealSlot> meals)
    {
        this.meals = meals;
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
