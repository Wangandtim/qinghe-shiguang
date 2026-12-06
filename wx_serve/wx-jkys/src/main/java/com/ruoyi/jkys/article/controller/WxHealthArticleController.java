package com.ruoyi.jkys.article.controller;

import java.util.List;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.jkys.article.domain.WxHealthArticle;
import com.ruoyi.jkys.article.service.IWxHealthArticleService;
import com.ruoyi.jkys.article.util.HealthArticleTextUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康科普文章接口。
 */
@RestController
@RequestMapping("/wxapi/article")
public class WxHealthArticleController extends BaseController
{
    @Autowired
    private IWxHealthArticleService wxHealthArticleService;

    @GetMapping("/config")
    public AjaxResult config()
    {
        return success(wxHealthArticleService.getConfig());
    }

    @GetMapping("/list")
    public TableDataInfo list(WxHealthArticle query)
    {
        startPage();
        List<WxHealthArticle> list = wxHealthArticleService.selectArticleList(query);
        return getDataTable(list);
    }

    @GetMapping("/brief")
    public AjaxResult brief(@RequestParam(value = "limit", defaultValue = "3") Integer limit,
                            @RequestParam(value = "nonce", defaultValue = "") String nonce,
                            @RequestParam(value = "tag", defaultValue = "") String tag)
    {
        return success(wxHealthArticleService.getBrief(limit == null ? 3 : limit, nonce, tag));
    }

    @GetMapping("/search")
    public AjaxResult search(@RequestParam(value = "q", defaultValue = "") String q,
                             @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                             @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize)
    {
        String normalized = HealthArticleTextUtils.normalizeQuery(q);
        if (normalized == null)
        {
            return AjaxResult.error(400, "检索词长度需在2-60个字符之间");
        }
        return success(wxHealthArticleService.search(normalized,
                pageNum == null ? 1 : pageNum,
                pageSize == null ? 10 : pageSize));
    }

    @GetMapping("/{articleId}")
    public AjaxResult getInfo(@PathVariable("articleId") Long articleId)
    {
        return success(wxHealthArticleService.selectArticleById(articleId));
    }
}
