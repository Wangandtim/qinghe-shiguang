package com.ruoyi.jkys.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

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
import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.service.IWxDishService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 菜品信息Controller
 *
 * @author sac
 * @date 2026-11-03
 */
@RestController
@RequestMapping("/wxapi/dish")
public class WxDishController extends BaseController {
    @Autowired
    private IWxDishService wxDishService;

    /**
     * 查询菜品信息列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxDish wxDish) {
        startPage();
        List<WxDish> list = wxDishService.selectWxDishList(wxDish);
        return getDataTable(list);
    }

    /**
     * 导出菜品信息列表
     */
    @Log(title = "菜品信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxDish wxDish) {
        List<WxDish> list = wxDishService.selectWxDishList(wxDish);
        ExcelUtil<WxDish> util = new ExcelUtil<WxDish>(WxDish.class);
        util.exportExcel(response, list, "菜品信息数据");
    }

    /**
     * 获取菜品信息详细信息
     */
    @GetMapping(value = "/{dishId}")
    public AjaxResult getInfo(@PathVariable("dishId") Long dishId) {
        return success(wxDishService.selectWxDishByDishId(dishId));
    }

    /**
     * 新增菜品信息
     */
    @Log(title = "菜品信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WxDish wxDish) {
        return toAjax(wxDishService.insertWxDish(wxDish));
    }

    /**
     * 修改菜品信息
     */
    @Log(title = "菜品信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WxDish wxDish) {
        return toAjax(wxDishService.updateWxDish(wxDish));
    }

    /**
     * 删除菜品信息
     */
    @Log(title = "菜品信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dishIds}")
    public AjaxResult remove(@PathVariable Long[] dishIds) {
        return toAjax(wxDishService.deleteWxDishByDishIds(dishIds));
    }
}
