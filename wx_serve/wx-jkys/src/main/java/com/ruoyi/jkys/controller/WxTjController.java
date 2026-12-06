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
import com.ruoyi.jkys.domain.WxTj;
import com.ruoyi.jkys.service.IWxTjService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 饮食推荐Controller
 * 
 * @author sac
 * @date 2024-02-03
 */
@RestController
@RequestMapping("/wxapi/tj")
public class WxTjController extends BaseController
{
    @Autowired
    private IWxTjService wxTjService;

    /**
     * 查询饮食推荐列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxTj wxTj)
    {
        startPage();
        List<WxTj> list = wxTjService.selectWxTjList(wxTj);
        return getDataTable(list);
    }

    /**
     * 导出饮食推荐列表
     */
    @Log(title = "饮食推荐", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxTj wxTj)
    {
        List<WxTj> list = wxTjService.selectWxTjList(wxTj);
        ExcelUtil<WxTj> util = new ExcelUtil<WxTj>(WxTj.class);
        util.exportExcel(response, list, "饮食推荐数据");
    }

    /**
     * 获取饮食推荐详细信息
     */
    @GetMapping(value = "/{foodId}")
    public AjaxResult getInfo(@PathVariable("foodId") Long foodId)
    {
        return success(wxTjService.selectWxTjByFoodId(foodId));
    }

    /**
     * 新增饮食推荐
     */
    @Log(title = "饮食推荐", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WxTj wxTj)
    {
        return toAjax(wxTjService.insertWxTj(wxTj));
    }

    /**
     * 修改饮食推荐
     */
    @Log(title = "饮食推荐", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WxTj wxTj)
    {
        return toAjax(wxTjService.updateWxTj(wxTj));
    }

    /**
     * 删除饮食推荐
     */
    @Log(title = "饮食推荐", businessType = BusinessType.DELETE)
	@DeleteMapping("/{foodIds}")
    public AjaxResult remove(@PathVariable Long[] foodIds)
    {
        return toAjax(wxTjService.deleteWxTjByFoodIds(foodIds));
    }
}
