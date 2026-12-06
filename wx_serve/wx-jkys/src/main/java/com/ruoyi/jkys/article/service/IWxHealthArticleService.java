package com.ruoyi.jkys.article.service;

import java.util.List;
import com.ruoyi.jkys.article.domain.ArticleSearchResult;
import com.ruoyi.jkys.article.domain.HealthArticleConfig;
import com.ruoyi.jkys.article.domain.WxHealthArticle;

/**
 * 健康科普文章服务。
 */
public interface IWxHealthArticleService
{
    HealthArticleConfig getConfig();

    List<WxHealthArticle> selectArticleList(WxHealthArticle query);

    WxHealthArticle selectArticleById(Long articleId);

    List<WxHealthArticle> getBrief(int limit, String nonce, String tag);

    ArticleSearchResult search(String q, int pageNum, int pageSize);

    List<WxHealthArticle> selectArticleManageList(WxHealthArticle query);

    WxHealthArticle selectArticleManageById(Long articleId);

    int insertArticle(WxHealthArticle article);

    int updateArticle(WxHealthArticle article);

    int deleteArticleByIds(Long[] articleIds);
}
