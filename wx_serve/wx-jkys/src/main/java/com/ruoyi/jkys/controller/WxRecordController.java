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
import com.ruoyi.jkys.domain.WxRecord;
import com.ruoyi.jkys.service.IWxRecordService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 饮食记录Controller
 *
 * @author sac
 * @date 2024-02-02
 */
@RestController
@RequestMapping("/wxapi/record")
public class WxRecordController extends BaseController {
    @Autowired
    private IWxRecordService wxRecordService;

    /**
     * 查询饮食记录列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxRecord wxRecord) {
        wxRecord.setPr(WxUserContext.nickNameOr(wxRecord.getPr()));
        startPage();
        List<WxRecord> list = wxRecordService.selectWxRecordList(wxRecord);
        return getDataTable(list);
    }

    /**
     * 导出饮食记录列表
     */
    @Log(title = "饮食记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxRecord wxRecord) {
        List<WxRecord> list = wxRecordService.selectWxRecordList(wxRecord);
        ExcelUtil<WxRecord> util = new ExcelUtil<WxRecord>(WxRecord.class);
        util.exportExcel(response, list, "饮食记录数据");
    }

    /**
     * 获取饮食记录详细信息
     */
    @GetMapping(value = "/{recordId}")
    public AjaxResult getInfo(@PathVariable("recordId") Long recordId) {
        WxRecord record = wxRecordService.selectWxRecordByRecordId(recordId);
        if (record != null && !ownedByCurrentUser(record.getPr())) {
            return AjaxResult.error(403, "无权查看他人记录");
        }
        return success(record);
    }

    /**
     * 新增饮食记录
     */
    @Log(title = "饮食记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WxRecord wxRecord) {
        wxRecord.setPr(WxUserContext.nickNameOr(wxRecord.getPr()));
        return toAjax(wxRecordService.insertWxRecord(wxRecord));
    }

    /**
     * 修改饮食记录
     */
    @Log(title = "饮食记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WxRecord wxRecord) {
        wxRecord.setPr(WxUserContext.nickNameOr(wxRecord.getPr()));
        if (wxRecord.getRecordId() != null) {
            WxRecord existing = wxRecordService.selectWxRecordByRecordId(wxRecord.getRecordId());
            if (existing != null && !ownedByCurrentUser(existing.getPr())) {
                return AjaxResult.error(403, "无权修改他人记录");
            }
        }
        return toAjax(wxRecordService.updateWxRecord(wxRecord));
    }

    /**
     * 删除饮食记录
     */
    @Log(title = "饮食记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{recordIds}")
    public AjaxResult remove(@PathVariable Long[] recordIds) {
        for (Long recordId : recordIds) {
            WxRecord record = wxRecordService.selectWxRecordByRecordId(recordId);
            if (record != null && !ownedByCurrentUser(record.getPr())) {
                return AjaxResult.error(403, "无权删除他人记录");
            }
        }
        return toAjax(wxRecordService.deleteWxRecordByRecordIds(recordIds));
    }

    /**
     * 查询饮食记录列表
     */
    @GetMapping("/wxAllList")
    public TableDataInfo wxAllList(WxRecord wxRecord) {
        wxRecord.setPr(WxUserContext.nickNameOr(wxRecord.getPr()));
        startPage();
        List<WxRecord> list = wxRecordService.selectWxRecordList(wxRecord);
        return getDataTable(list);
    }

    private boolean ownedByCurrentUser(String pr) {
        String current = WxUserContext.nickNameOr("");
        return current.isEmpty() || current.equals(pr);
    }
}
