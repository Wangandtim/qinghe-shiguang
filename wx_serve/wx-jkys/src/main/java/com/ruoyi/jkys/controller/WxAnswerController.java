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
import com.ruoyi.jkys.domain.WxAnswer;
import com.ruoyi.jkys.service.IWxAnswerService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 题库信息Controller
 *
 * @author sac
 * @date 2024-02-03
 */
@RestController
@RequestMapping("/wxapi/answer")
public class WxAnswerController extends BaseController
{
    @Autowired
    private IWxAnswerService wxAnswerService;

    /**
     * 查询题库信息列表
     */
    @GetMapping("/list")
    public TableDataInfo list(WxAnswer wxAnswer)
    {
        startPage();
        List<WxAnswer> list = wxAnswerService.selectWxAnswerList(wxAnswer);
        return getDataTable(list);
    }

    /**
     * 导出题库信息列表
     */
    @Log(title = "题库信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, WxAnswer wxAnswer)
    {
        List<WxAnswer> list = wxAnswerService.selectWxAnswerList(wxAnswer);
        ExcelUtil<WxAnswer> util = new ExcelUtil<WxAnswer>(WxAnswer.class);
        util.exportExcel(response, list, "题库信息数据");
    }

    /**
     * 获取题库信息详细信息
     */
    @GetMapping(value = "/{answerId}")
    public AjaxResult getInfo(@PathVariable("answerId") Long answerId)
    {
        return success(wxAnswerService.selectWxAnswerByAnswerId(answerId));
    }

    /**
     * 新增题库信息
     */
    @Log(title = "题库信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody WxAnswer wxAnswer)
    {
        return toAjax(wxAnswerService.insertWxAnswer(wxAnswer));
    }

    /**
     * 修改题库信息
     */
    @Log(title = "题库信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody WxAnswer wxAnswer)
    {
        return toAjax(wxAnswerService.updateWxAnswer(wxAnswer));
    }

    /**
     * 删除题库信息
     */
	@DeleteMapping("/{answerIds}")
    public AjaxResult remove(@PathVariable Long[] answerIds)
    {
        return toAjax(wxAnswerService.deleteWxAnswerByAnswerIds(answerIds));
    }
}
