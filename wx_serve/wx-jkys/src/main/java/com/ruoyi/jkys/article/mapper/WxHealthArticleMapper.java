package com.ruoyi.jkys.article.mapper;

import java.util.List;
import com.ruoyi.jkys.article.domain.WxHealthArticle;

/**
 * 健康科普离线文章 Mapper。
 */
public interface WxHealthArticleMapper
{
    List<WxHealthArticle> selectArticleList(WxHealthArticle query);

    WxHealthArticle selectArticleById(Long articleId);

    List<WxHealthArticle> selectBriefArticles();

    List<WxHealthArticle> selectArticleManageList(WxHealthArticle query);

    WxHealthArticle selectArticleManageById(Long articleId);

    int insertArticle(WxHealthArticle article);

    int updateArticle(WxHealthArticle article);

    int deleteArticleByIds(Long[] articleIds);
}
