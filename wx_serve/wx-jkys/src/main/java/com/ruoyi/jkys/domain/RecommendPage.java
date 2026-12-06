package com.ruoyi.jkys.domain;

import java.util.Collections;
import java.util.List;

/**
 * 内存分页结果（推荐接口使用）
 */
public class RecommendPage<T>
{
    private List<T> rows = Collections.emptyList();
    private long total;
    private int pageNum;
    private int pageSize;
    private boolean personalized;

    public RecommendPage()
    {
    }

    public RecommendPage(List<T> rows, long total, int pageNum, int pageSize)
    {
        this.rows = rows;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    public List<T> getRows()
    {
        return rows;
    }

    public void setRows(List<T> rows)
    {
        this.rows = rows;
    }

    public long getTotal()
    {
        return total;
    }

    public void setTotal(long total)
    {
        this.total = total;
    }

    public int getPageNum()
    {
        return pageNum;
    }

    public void setPageNum(int pageNum)
    {
        this.pageNum = pageNum;
    }

    public int getPageSize()
    {
        return pageSize;
    }

    public void setPageSize(int pageSize)
    {
        this.pageSize = pageSize;
    }

    public boolean isPersonalized()
    {
        return personalized;
    }

    public void setPersonalized(boolean personalized)
    {
        this.personalized = personalized;
    }
}
