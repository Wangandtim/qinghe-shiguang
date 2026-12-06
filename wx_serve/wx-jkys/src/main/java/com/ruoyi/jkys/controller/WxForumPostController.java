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
import com.ruoyi.jkys.domain.WxForumPost;
import com.ruoyi.jkys.service.IWxForumPostService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 帖子信息Controller
 *
 * @author sac
 * @date 2024-12-09
 */
@RestController
@RequestMapping("/wxapi/post")
public class WxForumPostController extends BaseController
{
    @Autowired
    private IWxForumPostService wxForumPostService;

    /**
     * 查询帖子信息列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxForumPost wxForumPost)
    {
        startPage();
        List<WxForumPost> list = wxForumPostService.selectWxForumPostList(wxForumPost);
        return getDataTable(list);
    }

    /**
     * 导出帖子信息列表
     */
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxForumPost wxForumPost)
    {
        List<WxForumPost> list = wxForumPostService.selectWxForumPostList(wxForumPost);
        ExcelUtil<WxForumPost> util = new ExcelUtil<WxForumPost>(WxForumPost.class);
        util.exportExcel(response, list, "帖子信息数据");
    }

    /**
     * 获取帖子信息详细信息
     */
    @GetMapping(value = "/{infoId}")
    public AjaxResult getInfo(@PathVariable("infoId") Long infoId)
    {
        return success(wxForumPostService.selectWxForumPostByInfoId(infoId));
    }

    /**
     * 新增帖子信息
     */
    @PostMapping
    public AjaxResult add(@RequestBody WxForumPost wxForumPost)
    {
        return toAjax(wxForumPostService.insertWxForumPost(wxForumPost));
    }

    /**
     * 修改帖子信息
     */
    @PutMapping
    public AjaxResult edit(@RequestBody WxForumPost wxForumPost)
    {
        return toAjax(wxForumPostService.updateWxForumPost(wxForumPost));
    }

    /**
     * 删除帖子信息
     */
	@DeleteMapping("/{infoIds}")
    public AjaxResult remove(@PathVariable Long[] infoIds)
    {
        return toAjax(wxForumPostService.deleteWxForumPostByInfoIds(infoIds));
    }
}
