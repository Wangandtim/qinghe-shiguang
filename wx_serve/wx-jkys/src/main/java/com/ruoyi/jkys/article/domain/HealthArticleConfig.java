package com.ruoyi.jkys.article.domain;

/**
 * 健康文章功能开关。
 */
public class HealthArticleConfig
{
    private boolean briefEnabled;
    private boolean searchEnabled;

    public HealthArticleConfig()
    {
    }

    public HealthArticleConfig(boolean briefEnabled, boolean searchEnabled)
    {
        this.briefEnabled = briefEnabled;
        this.searchEnabled = searchEnabled;
    }

    public boolean isBriefEnabled()
    {
        return briefEnabled;
    }

    public void setBriefEnabled(boolean briefEnabled)
    {
        this.briefEnabled = briefEnabled;
    }

    public boolean isSearchEnabled()
    {
        return searchEnabled;
    }

    public void setSearchEnabled(boolean searchEnabled)
    {
        this.searchEnabled = searchEnabled;
    }
}
