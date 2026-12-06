package com.ruoyi.jkys.meal.domain;

import java.util.List;

/**
 * 三餐推荐使用的用户资料。
 */
public class MealProfile
{
    private String nickName;
    private String sex;
    private Integer age;
    private Double height;
    private Double weight;
    private Double bmi;
    private String bmiLevel;
    private String activityLabel;
    private String goalLabel;
    private List<String> preferences;

    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public String getSex()
    {
        return sex;
    }

    public void setSex(String sex)
    {
        this.sex = sex;
    }

    public Integer getAge()
    {
        return age;
    }

    public void setAge(Integer age)
    {
        this.age = age;
    }

    public Double getHeight()
    {
        return height;
    }

    public void setHeight(Double height)
    {
        this.height = height;
    }

    public Double getWeight()
    {
        return weight;
    }

    public void setWeight(Double weight)
    {
        this.weight = weight;
    }

    public Double getBmi()
    {
        return bmi;
    }

    public void setBmi(Double bmi)
    {
        this.bmi = bmi;
    }

    public String getBmiLevel()
    {
        return bmiLevel;
    }

    public void setBmiLevel(String bmiLevel)
    {
        this.bmiLevel = bmiLevel;
    }

    public String getActivityLabel()
    {
        return activityLabel;
    }

    public void setActivityLabel(String activityLabel)
    {
        this.activityLabel = activityLabel;
    }

    public String getGoalLabel()
    {
        return goalLabel;
    }

    public void setGoalLabel(String goalLabel)
    {
        this.goalLabel = goalLabel;
    }

    public List<String> getPreferences()
    {
        return preferences;
    }

    public void setPreferences(List<String> preferences)
    {
        this.preferences = preferences;
    }
}
