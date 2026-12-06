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
import com.ruoyi.jkys.domain.WxDietPlan;
import com.ruoyi.jkys.service.IWxDietPlanService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 饮食计划Controller
 *
 * @author sac
 * @date 2025-01-08
 */
@RestController
@RequestMapping("/wxapi/plan")
public class WxDietPlanController extends BaseController {
    @Autowired
    private IWxDietPlanService wxDietPlanService;

    /**
     * 查询饮食计划列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxDietPlan wxDietPlan) {
        startPage();
        List<WxDietPlan> list = wxDietPlanService.selectWxDietPlanList(wxDietPlan);
        return getDataTable(list);
    }

    /**
     * 导出饮食计划列表
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxDietPlan wxDietPlan) {
        List<WxDietPlan> list = wxDietPlanService.selectWxDietPlanList(wxDietPlan);
        ExcelUtil<WxDietPlan> util = new ExcelUtil<WxDietPlan>(WxDietPlan.class);
        util.exportExcel(response, list, "饮食计划数据");
    }

    /**
     * 获取饮食计划详细信息
     */
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(wxDietPlanService.selectWxDietPlanById(id));
    }

    /**
     * 新增饮食计划
     */
    @PostMapping
    public AjaxResult add(@RequestBody WxDietPlan wxDietPlan) {
        return toAjax(wxDietPlanService.insertWxDietPlan(wxDietPlan));
    }

    /**
     * 修改饮食计划
     */
    @PutMapping
    public AjaxResult edit(@RequestBody WxDietPlan wxDietPlan) {
        return toAjax(wxDietPlanService.updateWxDietPlan(wxDietPlan));
    }

    /**
     * 删除饮食计划
     */
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(wxDietPlanService.deleteWxDietPlanByIds(ids));
    }

    @GetMapping("/wxAllList")
    public TableDataInfo wxAllList(WxDietPlan wxDietPlan) {
        List<WxDietPlan> list = wxDietPlanService.selectWxDietPlanList(wxDietPlan);
        return getDataTable(list);
    }

    @PostMapping("/wxAdd")
    public AjaxResult wxAdd(@RequestBody WxDietPlan wxDietPlan) {
        System.out.println(wxDietPlan);
        return toAjax(wxDietPlanService.insertWxDietPlan(wxDietPlan));
    }

}
