package com.ruoyi.jkys.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 用户信息对象 wx_userinfo
 *
 * @author sac
 * @date 2024-02-03
 */
public class WxUserinfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID")
    private Long userId;

    /** 微信昵称 */
    @Excel(name = "微信昵称")
    private String userNk;

    /** 用户姓名 */
    @Excel(name = "用户姓名")
    private String userName;

    /** 用户性别 */
    @Excel(name = "用户性别")
    private String userSex;

    /** 用户生日 */
    @Excel(name = "用户生日")
    private String userBr;

    /** 用户身高 */
    @Excel(name = "用户身高")
    private String userSg;

    /** 用户体重 */
    @Excel(name = "用户体重")
    private String userTz;

    /** 活动量：sedentary/light/moderate/active/very_active */
    @Excel(name = "活动量")
    private String activityLevel;

    /** 目标：lose/maintain/gain */
    @Excel(name = "目标")
    private String fitnessGoal;

    /** 忌口/偏好，逗号分隔 */
    @Excel(name = "忌口偏好")
    private String dietPreferences;

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }
    public void setUserNk(String userNk)
    {
        this.userNk = userNk;
    }

    public String getUserNk()
    {
        return userNk;
    }
    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getUserName()
    {
        return userName;
    }
    public void setUserSex(String userSex)
    {
        this.userSex = userSex;
    }

    public String getUserSex()
    {
        return userSex;
    }
    public void setUserBr(String userBr)
    {
        this.userBr = userBr;
    }

    public String getUserBr()
    {
        return userBr;
    }
    public void setUserSg(String userSg)
    {
        this.userSg = userSg;
    }

    public String getUserSg()
    {
        return userSg;
    }
    public void setUserTz(String userTz)
    {
        this.userTz = userTz;
    }

    public String getUserTz()
    {
        return userTz;
    }

    public void setActivityLevel(String activityLevel)
    {
        this.activityLevel = activityLevel;
    }

    public String getActivityLevel()
    {
        return activityLevel;
    }

    public void setFitnessGoal(String fitnessGoal)
    {
        this.fitnessGoal = fitnessGoal;
    }

    public String getFitnessGoal()
    {
        return fitnessGoal;
    }

    public void setDietPreferences(String dietPreferences)
    {
        this.dietPreferences = dietPreferences;
    }

    public String getDietPreferences()
    {
        return dietPreferences;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("userId", getUserId())
            .append("userNk", getUserNk())
            .append("userName", getUserName())
            .append("userSex", getUserSex())
            .append("userBr", getUserBr())
            .append("userSg", getUserSg())
            .append("userTz", getUserTz())
            .append("activityLevel", getActivityLevel())
            .append("fitnessGoal", getFitnessGoal())
            .append("dietPreferences", getDietPreferences())
            .append("createTime", getCreateTime())
            .toString();
    }
}
