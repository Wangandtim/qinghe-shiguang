package com.ruoyi.jkys.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.jkys.domain.WxBanner;
import com.ruoyi.jkys.service.IWxBannerService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 轮播图片Controller
 * 
 * @author sac
 * @date 2024-01-28
 */
@RestController
@RequestMapping("/wxapi/banner")
public class WxBannerController extends BaseController
{
    @Autowired
    private IWxBannerService wxBannerService;

    /**
     * 查询轮播图片列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxBanner wxBanner)
    {
        startPage();
        List<WxBanner> list = wxBannerService.selectWxBannerList(wxBanner);
        return getDataTable(list);
    }

    /**
     * 导出轮播图片列表
     */
    @Log(title = "轮播图片", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxBanner wxBanner)
    {
        List<WxBanner> list = wxBannerService.selectWxBannerList(wxBanner);
        ExcelUtil<WxBanner> util = new ExcelUtil<WxBanner>(WxBanner.class);
        util.exportExcel(response, list, "轮播图片数据");
    }

    /**
     * 获取轮播图片详细信息
     */
    @GetMapping(value = "/{bannerId}")
    public AjaxResult getInfo(@PathVariable("bannerId") Long bannerId)
    {
        return success(wxBannerService.selectWxBannerByBannerId(bannerId));
    }

    /**
     * 新增轮播图片
     */
    @Log(title = "轮播图片", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WxBanner wxBanner)
    {
        return toAjax(wxBannerService.insertWxBanner(wxBanner));
    }

    /**
     * 修改轮播图片
     */
    @Log(title = "轮播图片", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WxBanner wxBanner)
    {
        return toAjax(wxBannerService.updateWxBanner(wxBanner));
    }

    /**
     * 删除轮播图片
     */
    @Log(title = "轮播图片", businessType = BusinessType.DELETE)
	@DeleteMapping("/{bannerIds}")
    public AjaxResult remove(@PathVariable Long[] bannerIds)
    {
        return toAjax(wxBannerService.deleteWxBannerByBannerIds(bannerIds));
    }
}
