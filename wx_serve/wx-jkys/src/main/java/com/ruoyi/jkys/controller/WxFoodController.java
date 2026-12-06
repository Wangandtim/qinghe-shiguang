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
import com.ruoyi.jkys.domain.WxFood;
import com.ruoyi.jkys.service.IWxFoodService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 食物信息Controller
 *
 * @author sac
 * @date 2024-01-28
 */
@RestController
@RequestMapping("/wxapi/food")
public class WxFoodController extends BaseController {
    @Autowired
    private IWxFoodService wxFoodService;

    /**
     * 查询食物信息列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxFood wxFood) {
        startPage();
        List<WxFood> list = wxFoodService.selectWxFoodList(wxFood);
        return getDataTable(list);
    }

    /**
     * 导出食物信息列表
     */
    @Log(title = "食物信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxFood wxFood) {
        List<WxFood> list = wxFoodService.selectWxFoodList(wxFood);
        ExcelUtil<WxFood> util = new ExcelUtil<WxFood>(WxFood.class);
        util.exportExcel(response, list, "食物信息数据");
    }

    /**
     * 获取食物信息详细信息
     */
    @GetMapping(value = "/{foodId}")
    public AjaxResult getInfo(@PathVariable("foodId") Long foodId) {
        return success(wxFoodService.selectWxFoodByFoodId(foodId));
    }

    /**
     * 新增食物信息
     */
    @Log(title = "食物信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WxFood wxFood) {
        return toAjax(wxFoodService.insertWxFood(wxFood));
    }

    /**
     * 修改食物信息
     */
    @Log(title = "食物信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WxFood wxFood) {
        return toAjax(wxFoodService.updateWxFood(wxFood));
    }

    /**
     * 删除食物信息
     */
    @Log(title = "食物信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{foodIds}")
    public AjaxResult remove(@PathVariable Long[] foodIds) {
        return toAjax(wxFoodService.deleteWxFoodByFoodIds(foodIds));
    }

    /**
     * 查询食物信息列表
     */
    @GetMapping("/wxAllList")
    public TableDataInfo wxAllList(WxFood wxFood) {
        List<WxFood> list = wxFoodService.selectWxFoodList(wxFood);
        return getDataTable(list);
    }
}
