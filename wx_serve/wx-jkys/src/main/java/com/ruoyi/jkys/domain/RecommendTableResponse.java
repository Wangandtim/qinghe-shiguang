package com.ruoyi.jkys.domain;

import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 推荐分页响应：在标准 TableDataInfo 上补充是否个性化。
 */
public class RecommendTableResponse extends TableDataInfo
{
    private boolean personalized;

    public boolean isPersonalized()
    {
        return personalized;
    }

    public void setPersonalized(boolean personalized)
    {
        this.personalized = personalized;
    }
}
