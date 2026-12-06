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
import com.ruoyi.jkys.domain.WxInfomation;
import com.ruoyi.jkys.service.IWxInfomationService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 资讯记录Controller
 * 
 * @author sac
 * @date 2024-01-28
 */
@RestController
@RequestMapping("/wxapi/infomation")
public class WxInfomationController extends BaseController
{
    @Autowired
    private IWxInfomationService wxInfomationService;

    /**
     * 查询资讯记录列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxInfomation wxInfomation)
    {
        startPage();
        List<WxInfomation> list = wxInfomationService.selectWxInfomationList(wxInfomation);
        return getDataTable(list);
    }

    /**
     * 导出资讯记录列表
     */
    @Log(title = "资讯记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxInfomation wxInfomation)
    {
        List<WxInfomation> list = wxInfomationService.selectWxInfomationList(wxInfomation);
        ExcelUtil<WxInfomation> util = new ExcelUtil<WxInfomation>(WxInfomation.class);
        util.exportExcel(response, list, "资讯记录数据");
    }

    /**
     * 获取资讯记录详细信息
     */
    @GetMapping(value = "/{recordId}")
    public AjaxResult getInfo(@PathVariable("recordId") Long recordId)
    {
        return success(wxInfomationService.selectWxInfomationByRecordId(recordId));
    }

    /**
     * 新增资讯记录
     */
    @Log(title = "资讯记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WxInfomation wxInfomation)
    {
        return toAjax(wxInfomationService.insertWxInfomation(wxInfomation));
    }

    /**
     * 修改资讯记录
     */
    @Log(title = "资讯记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WxInfomation wxInfomation)
    {
        return toAjax(wxInfomationService.updateWxInfomation(wxInfomation));
    }

    /**
     * 删除资讯记录
     */
    @Log(title = "资讯记录", businessType = BusinessType.DELETE)
	@DeleteMapping("/{recordIds}")
    public AjaxResult remove(@PathVariable Long[] recordIds)
    {
        return toAjax(wxInfomationService.deleteWxInfomationByRecordIds(recordIds));
    }
}
