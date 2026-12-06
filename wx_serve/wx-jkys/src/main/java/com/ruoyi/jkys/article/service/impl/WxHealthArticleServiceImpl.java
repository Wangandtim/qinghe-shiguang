package com.ruoyi.jkys.article.service.impl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.ruoyi.jkys.article.client.EuropePmcClient;
import com.ruoyi.jkys.article.client.EuropePmcSearchClient;
import com.ruoyi.jkys.article.domain.ArticleSearchItem;
import com.ruoyi.jkys.article.domain.ArticleSearchResult;
import com.ruoyi.jkys.article.domain.HealthArticleConfig;
import com.ruoyi.jkys.article.domain.WxHealthArticle;
import com.ruoyi.jkys.article.mapper.WxHealthArticleMapper;
import com.ruoyi.jkys.article.service.IWxHealthArticleService;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.jkys.article.util.HealthArticleTextUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 健康科普文章服务实现。
 */
@Service
public class WxHealthArticleServiceImpl implements IWxHealthArticleService
{
    private static final Logger logger = LoggerFactory.getLogger(WxHealthArticleServiceImpl.class);
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final String DEGRADED_MESSAGE = "联网检索暂不可用，已展示本地精选";

    @Autowired
    private WxHealthArticleMapper wxHealthArticleMapper;

    @Autowired
    private EuropePmcSearchClient europePmcClient;

    @Value("${health.article.brief.enabled:true}")
    private boolean briefEnabled = true;

    @Value("${health.article.search.enabled:true}")
    private boolean searchEnabled = true;

    @Override
    public HealthArticleConfig getConfig()
    {
        return new HealthArticleConfig(briefEnabled, searchEnabled);
    }

    @Override
    public List<WxHealthArticle> selectArticleList(WxHealthArticle query)
    {
        return wxHealthArticleMapper.selectArticleList(query);
    }

    @Override
    public WxHealthArticle selectArticleById(Long articleId)
    {
        return wxHealthArticleMapper.selectArticleById(articleId);
    }

    @Override
    public List<WxHealthArticle> getBrief(int limit, String nonce, String tag)
    {
        if (!briefEnabled)
        {
            return Collections.emptyList();
        }
        return buildBrief(limit, nonce, tag, LocalDate.now(ZONE));
    }

    /**
     * 包内可见，便于单元测试固定日期。
     */
    List<WxHealthArticle> buildBrief(int limit, String nonce, String tag, LocalDate date)
    {
        int safeLimit = clamp(limit, 1, 5);
        List<WxHealthArticle> all = wxHealthArticleMapper.selectBriefArticles();
        if (all == null)
        {
            all = Collections.emptyList();
        }

        String safeTag = HealthArticleTextUtils.sanitizeToken(tag, 32);
        List<WxHealthArticle> candidates;
        if (!safeTag.isEmpty())
        {
            candidates = filterByTag(all, safeTag);
            if (candidates.isEmpty())
            {
                candidates = filterByTag(all, "通用");
            }
            if (candidates.isEmpty())
            {
                candidates = new ArrayList<>(all);
            }
        }
        else
        {
            candidates = new ArrayList<>(all);
        }

        List<WxHealthArticle> shuffled = new ArrayList<>(candidates);
        String safeNonce = HealthArticleTextUtils.sanitizeToken(nonce, 64);
        long seed = HealthArticleTextUtils.deterministicSeed(date + "|" + safeNonce + "|" + safeTag);
        Collections.shuffle(shuffled, new Random(seed));
        int end = Math.min(safeLimit, shuffled.size());
        return new ArrayList<>(shuffled.subList(0, end));
    }

    @Override
    public ArticleSearchResult search(String q, int pageNum, int pageSize)
    {
        int page = clamp(pageNum, 1, 20);
        int size = clamp(pageSize, 1, 20);
        String normalized = HealthArticleTextUtils.normalizeQuery(q);
        if (normalized == null || !searchEnabled)
        {
            return degradedResult();
        }

        try
        {
            EuropePmcClient.SearchPage pageResult = europePmcClient.search(normalized, page, size);
            ArticleSearchResult result = new ArticleSearchResult();
            result.setDegraded(false);
            result.setFromCache(pageResult.isFromCache());
            result.setHasMore(pageResult.isHasMore());
            result.setItems(pageResult.getItems());
            return result;
        }
        catch (Exception ex)
        {
            logger.warn("health article search degraded: type={}", ex.getClass().getSimpleName());
            return degradedResult();
        }
    }

    @Override
    public List<WxHealthArticle> selectArticleManageList(WxHealthArticle query)
    {
        return wxHealthArticleMapper.selectArticleManageList(query);
    }

    @Override
    public WxHealthArticle selectArticleManageById(Long articleId)
    {
        return wxHealthArticleMapper.selectArticleManageById(articleId);
    }

    @Override
    public int insertArticle(WxHealthArticle article)
    {
        if (article.getStatus() == null || article.getStatus().isEmpty())
        {
            article.setStatus("0");
        }
        if (article.getSort() == null)
        {
            article.setSort(0);
        }
        Date now = DateUtils.getNowDate();
        article.setCreateTime(now);
        article.setUpdateTime(now);
        return wxHealthArticleMapper.insertArticle(article);
    }

    @Override
    public int updateArticle(WxHealthArticle article)
    {
        article.setUpdateTime(DateUtils.getNowDate());
        return wxHealthArticleMapper.updateArticle(article);
    }

    @Override
    public int deleteArticleByIds(Long[] articleIds)
    {
        return wxHealthArticleMapper.deleteArticleByIds(articleIds);
    }

    private ArticleSearchResult degradedResult()
    {
        ArticleSearchResult result = new ArticleSearchResult();
        result.setDegraded(true);
        result.setMessage(DEGRADED_MESSAGE);
        try
        {
            List<WxHealthArticle> local = buildBrief(3, "", "", LocalDate.now(ZONE));
            result.setItems(toSearchItems(local));
        }
        catch (Exception ex)
        {
            logger.warn("health article local fallback unavailable: type={}", ex.getClass().getSimpleName());
            result.setItems(Collections.emptyList());
        }
        return result;
    }

    private List<ArticleSearchItem> toSearchItems(List<WxHealthArticle> articles)
    {
        List<ArticleSearchItem> items = new ArrayList<>();
        for (WxHealthArticle article : articles)
        {
            ArticleSearchItem item = new ArticleSearchItem();
            item.setTitle(article.getTitle());
            item.setAuthors("青禾食光");
            item.setJournal("离线精选");
            item.setPubYear("");
            item.setDoi("");
            item.setPmid("");
            item.setUrl(article.getSourceUrl());
            item.setAbstractText(HealthArticleTextUtils.truncate(article.getSummary(), 500));
            item.setSource(article.getSourceName());
            items.add(item);
        }
        return items;
    }

    private List<WxHealthArticle> filterByTag(List<WxHealthArticle> articles, String tag)
    {
        List<WxHealthArticle> result = new ArrayList<>();
        for (WxHealthArticle article : articles)
        {
            if (hasTag(article.getTags(), tag))
            {
                result.add(article);
            }
        }
        return result;
    }

    private boolean hasTag(String tags, String tag)
    {
        if (tags == null || tag == null)
        {
            return false;
        }
        for (String part : tags.split(","))
        {
            if (part.trim().equals(tag))
            {
                return true;
            }
        }
        return false;
    }

    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }
}
