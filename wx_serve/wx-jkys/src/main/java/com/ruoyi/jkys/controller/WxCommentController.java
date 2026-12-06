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
import com.ruoyi.jkys.domain.WxComment;
import com.ruoyi.jkys.service.IWxCommentService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 评论信息Controller
 *
 * @author sac
 * @date 2024-12-09
 */
@RestController
@RequestMapping("/wxapi/comment")
public class WxCommentController extends BaseController
{
    @Autowired
    private IWxCommentService wxCommentService;

    /**
     * 查询评论信息列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxComment wxComment)
    {
        startPage();
        List<WxComment> list = wxCommentService.selectWxCommentList(wxComment);
        return getDataTable(list);
    }

    /**
     * 导出评论信息列表
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxComment wxComment)
    {
        List<WxComment> list = wxCommentService.selectWxCommentList(wxComment);
        ExcelUtil<WxComment> util = new ExcelUtil<WxComment>(WxComment.class);
        util.exportExcel(response, list, "评论信息数据");
    }

    /**
     * 获取评论信息详细信息
     */
    @GetMapping(value = "/{pjId}")
    public AjaxResult getInfo(@PathVariable("pjId") Long pjId)
    {
        return success(wxCommentService.selectWxCommentByPjId(pjId));
    }

    /**
     * 新增评论信息
     */
    @PostMapping
    public AjaxResult add(@RequestBody WxComment wxComment)
    {
        return toAjax(wxCommentService.insertWxComment(wxComment));
    }

    /**
     * 修改评论信息
     */
    @PutMapping
    public AjaxResult edit(@RequestBody WxComment wxComment)
    {
        return toAjax(wxCommentService.updateWxComment(wxComment));
    }

    /**
     * 删除评论信息
     */
	@DeleteMapping("/{pjIds}")
    public AjaxResult remove(@PathVariable Long[] pjIds)
    {
        return toAjax(wxCommentService.deleteWxCommentByPjIds(pjIds));
    }
}
