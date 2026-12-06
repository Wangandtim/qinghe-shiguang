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
import com.ruoyi.jkys.auth.WxUserContext;
import com.ruoyi.jkys.domain.WxUserinfo;
import com.ruoyi.jkys.service.IWxUserinfoService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户信息Controller
 *
 * @author sac
 * @date 2024-02-03
 */
@RestController
@RequestMapping("/wxapi/userinfo")
public class WxUserinfoController extends BaseController {
    @Autowired
    private IWxUserinfoService wxUserinfoService;

    /**
     * 查询用户信息列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxUserinfo wxUserinfo) {
        wxUserinfo.setUserNk(WxUserContext.nickNameOr(wxUserinfo.getUserNk()));
        startPage();
        List<WxUserinfo> list = wxUserinfoService.selectWxUserinfoList(wxUserinfo);
        return getDataTable(list);
    }

    /**
     * 导出用户信息列表
     */
    @Log(title = "用户信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxUserinfo wxUserinfo) {
        List<WxUserinfo> list = wxUserinfoService.selectWxUserinfoList(wxUserinfo);
        ExcelUtil<WxUserinfo> util = new ExcelUtil<WxUserinfo>(WxUserinfo.class);
        util.exportExcel(response, list, "用户信息数据");
    }

    /**
     * 获取用户信息详细信息
     */
    @GetMapping(value = "/{userId}")
    public AjaxResult getInfo(@PathVariable("userId") Long userId) {
        WxUserinfo info = wxUserinfoService.selectWxUserinfoByUserId(userId);
        if (info != null && !ownedByCurrentUser(info.getUserNk())) {
            return AjaxResult.error(403, "无权查看他人资料");
        }
        return success(info);
    }


    /**
     * 修改用户信息
     */
    @PutMapping
    public AjaxResult edit(@RequestBody WxUserinfo wxUserinfo) {
        wxUserinfo.setUserNk(WxUserContext.nickNameOr(wxUserinfo.getUserNk()));
        if (wxUserinfo.getUserId() != null) {
            WxUserinfo existing = wxUserinfoService.selectWxUserinfoByUserId(wxUserinfo.getUserId());
            if (existing != null && !ownedByCurrentUser(existing.getUserNk())) {
                return AjaxResult.error(403, "无权修改他人资料");
            }
        }
        return toAjax(wxUserinfoService.updateWxUserinfo(wxUserinfo));
    }

    /**
     * 删除用户信息
     */
    @Log(title = "用户信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds) {
        for (Long userId : userIds) {
            WxUserinfo info = wxUserinfoService.selectWxUserinfoByUserId(userId);
            if (info != null && !ownedByCurrentUser(info.getUserNk())) {
                return AjaxResult.error(403, "无权删除他人资料");
            }
        }
        return toAjax(wxUserinfoService.deleteWxUserinfoByUserIds(userIds));
    }


    /**
     * 新增用户信息
     */
    @PostMapping("/wxAdd")
    public AjaxResult add(@RequestBody WxUserinfo wxUserinfo) {
        wxUserinfo.setUserNk(WxUserContext.nickNameOr(wxUserinfo.getUserNk()));
        WxUserinfo existing = wxUserinfoService.selectWxUserinfoByUserNk(wxUserinfo.getUserNk());
        if (null == existing) {
            wxUserinfoService.insertWxUserinfo(wxUserinfo);
        } else {
            wxUserinfo.setUserId(existing.getUserId());
            wxUserinfoService.updateWxUserinfo(wxUserinfo);
            // 资料 v2 字段无条件写入，允许用户把忌口清空
            wxUserinfoService.updateWxUserinfoProfile(wxUserinfo);
        }
        WxUserinfo saved = wxUserinfoService.selectWxUserinfoByUserNk(wxUserinfo.getUserNk());
        return saved == null ? AjaxResult.error("保存失败") : success(saved);
    }

    private boolean ownedByCurrentUser(String userNk) {
        String current = WxUserContext.nickNameOr("");
        return current.isEmpty() || current.equals(userNk);
    }
}
