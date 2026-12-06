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
import com.ruoyi.jkys.auth.WxUserContext;
import com.ruoyi.jkys.domain.WxColl;
import com.ruoyi.jkys.service.IWxCollService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户收藏Controller
 *
 * @author sac
 * @date 2024-02-02
 */
@RestController
@RequestMapping("/wxapi/coll")
public class WxCollController extends BaseController {
    @Autowired
    private IWxCollService wxCollService;

    /**
     * 查询用户收藏列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxColl wxColl) {
        wxColl.setPr(WxUserContext.nickNameOr(wxColl.getPr()));
        startPage();
        List<WxColl> list = wxCollService.selectWxCollList(wxColl);
        return getDataTable(list);
    }

    /**
     * 导出用户收藏列表
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxColl wxColl) {
        List<WxColl> list = wxCollService.selectWxCollList(wxColl);
        ExcelUtil<WxColl> util = new ExcelUtil<WxColl>(WxColl.class);
        util.exportExcel(response, list, "用户收藏数据");
    }

    /**
     * 获取用户收藏详细信息
     */
    @GetMapping(value = "/{collId}")
    public AjaxResult getInfo(@PathVariable("collId") Long collId) {
        WxColl coll = wxCollService.selectWxCollByCollId(collId);
        if (coll != null && !ownedByCurrentUser(coll.getPr())) {
            return AjaxResult.error(403, "无权查看他人收藏");
        }
        return success(coll);
    }

    /**
     * 新增用户收藏
     */
    @PostMapping
    public AjaxResult add(@RequestBody WxColl wxColl) {
        wxColl.setPr(WxUserContext.nickNameOr(wxColl.getPr()));
        return toAjax(wxCollService.insertWxColl(wxColl));
    }

    /**
     * 修改用户收藏
     */
    @PutMapping
    public AjaxResult edit(@RequestBody WxColl wxColl) {
        wxColl.setPr(WxUserContext.nickNameOr(wxColl.getPr()));
        if (wxColl.getCollId() != null) {
            WxColl existing = wxCollService.selectWxCollByCollId(wxColl.getCollId());
            if (existing != null && !ownedByCurrentUser(existing.getPr())) {
                return AjaxResult.error(403, "无权修改他人收藏");
            }
        }
        return toAjax(wxCollService.updateWxColl(wxColl));
    }

    /**
     * 删除用户收藏
     */
    @DeleteMapping("/{collIds}")
    public AjaxResult remove(@PathVariable Long[] collIds) {
        for (Long collId : collIds) {
            WxColl coll = wxCollService.selectWxCollByCollId(collId);
            if (coll != null && !ownedByCurrentUser(coll.getPr())) {
                return AjaxResult.error(403, "无权删除他人收藏");
            }
        }
        return toAjax(wxCollService.deleteWxCollByCollIds(collIds));
    }

    private boolean ownedByCurrentUser(String pr) {
        String current = WxUserContext.nickNameOr("");
        return current.isEmpty() || current.equals(pr);
    }
}
