package com.ruoyi.jkys.article.controller;

import java.util.List;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.jkys.article.domain.WxHealthArticle;
import com.ruoyi.jkys.article.service.IWxHealthArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康文章管理接口。
 */
@RestController
@RequestMapping("/wxapi/article/admin")
public class WxHealthArticleAdminController extends BaseController
{
    @Autowired
    private IWxHealthArticleService wxHealthArticleService;

    @PreAuthorize("@ss.hasPermi('wxapi:article:list')")
    @GetMapping("/list")
    public TableDataInfo list(WxHealthArticle query)
    {
        startPage();
        List<WxHealthArticle> list = wxHealthArticleService.selectArticleManageList(query);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('wxapi:article:query')")
    @GetMapping("/{articleId}")
    public AjaxResult getInfo(@PathVariable("articleId") Long articleId)
    {
        return success(wxHealthArticleService.selectArticleManageById(articleId));
    }

    @PreAuthorize("@ss.hasPermi('wxapi:article:add')")
    @Log(title = "健康文章", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WxHealthArticle article)
    {
        return toAjax(wxHealthArticleService.insertArticle(article));
    }

    @PreAuthorize("@ss.hasPermi('wxapi:article:edit')")
    @Log(title = "健康文章", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WxHealthArticle article)
    {
        return toAjax(wxHealthArticleService.updateArticle(article));
    }

    @PreAuthorize("@ss.hasPermi('wxapi:article:remove')")
    @Log(title = "健康文章", businessType = BusinessType.DELETE)
    @DeleteMapping("/{articleIds}")
    public AjaxResult remove(@PathVariable Long[] articleIds)
    {
        return toAjax(wxHealthArticleService.deleteArticleByIds(articleIds));
    }
}
