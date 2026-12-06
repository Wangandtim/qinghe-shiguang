package com.ruoyi.jkys.article.domain;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 联网检索返回结构。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ArticleSearchResult
{
    private boolean degraded;
    private Boolean fromCache;
    private Boolean hasMore;
    private String message;
    private List<ArticleSearchItem> items;

    public boolean isDegraded()
    {
        return degraded;
    }

    public void setDegraded(boolean degraded)
    {
        this.degraded = degraded;
    }

    public Boolean getFromCache()
    {
        return fromCache;
    }

    public void setFromCache(Boolean fromCache)
    {
        this.fromCache = fromCache;
    }

    public Boolean getHasMore()
    {
        return hasMore;
    }

    public void setHasMore(Boolean hasMore)
    {
        this.hasMore = hasMore;
    }

    public String getMessage()
    {
        return message;
    }

    public void setMessage(String message)
    {
        this.message = message;
    }

    public List<ArticleSearchItem> getItems()
    {
        return items;
    }

    public void setItems(List<ArticleSearchItem> items)
    {
        this.items = items;
    }
}
