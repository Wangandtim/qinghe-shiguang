package com.ruoyi.jkys.article.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Europe PMC 检索结果条目。
 */
public class ArticleSearchItem
{
    private String title;
    private String authors;
    private String journal;
    private String pubYear;
    private String doi;
    private String pmid;
    private String url;

    /** JSON 字段名为 abstract，避免使用 Java 关键字。 */
    @JsonProperty("abstract")
    private String abstractText;

    private String source;

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getAuthors()
    {
        return authors;
    }

    public void setAuthors(String authors)
    {
        this.authors = authors;
    }

    public String getJournal()
    {
        return journal;
    }

    public void setJournal(String journal)
    {
        this.journal = journal;
    }

    public String getPubYear()
    {
        return pubYear;
    }

    public void setPubYear(String pubYear)
    {
        this.pubYear = pubYear;
    }

    public String getDoi()
    {
        return doi;
    }

    public void setDoi(String doi)
    {
        this.doi = doi;
    }

    public String getPmid()
    {
        return pmid;
    }

    public void setPmid(String pmid)
    {
        this.pmid = pmid;
    }

    public String getUrl()
    {
        return url;
    }

    public void setUrl(String url)
    {
        this.url = url;
    }

    @JsonProperty("abstract")
    public String getAbstractText()
    {
        return abstractText;
    }

    @JsonProperty("abstract")
    public void setAbstractText(String abstractText)
    {
        this.abstractText = abstractText;
    }

    public String getSource()
    {
        return source;
    }

    public void setSource(String source)
    {
        this.source = source;
    }
}
