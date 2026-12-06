package com.ruoyi.jkys.controller;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.jkys.auth.WxUserContext;
import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.domain.WxFood;
import com.ruoyi.jkys.domain.WxUserLike;
import com.ruoyi.jkys.service.IWxDishService;
import com.ruoyi.jkys.service.IWxFoodService;
import com.ruoyi.jkys.service.IWxUserLikeService;

/**
 * 菜品/食材喜欢（收藏）Controller
 */
@RestController
@RequestMapping("/wxapi/like")
public class WxUserLikeController extends BaseController
{
    @Autowired
    private IWxUserLikeService wxUserLikeService;

    @Autowired
    private IWxDishService wxDishService;

    @Autowired
    private IWxFoodService wxFoodService;

    @PostMapping("/toggle")
    public AjaxResult toggle(@RequestParam("userNk") String userNk,
                             @RequestParam(value = "type", defaultValue = "dish") String type,
                             @RequestParam("id") Long id)
    {
        userNk = WxUserContext.nickNameOr(userNk);
        boolean liked = wxUserLikeService.toggleLike(userNk, type, id);
        AjaxResult result = AjaxResult.success();
        result.put("liked", liked);
        return result;
    }

    @GetMapping("/status")
    public AjaxResult status(@RequestParam("userNk") String userNk,
                             @RequestParam(value = "type", defaultValue = "dish") String type,
                             @RequestParam("id") Long id)
    {
        userNk = WxUserContext.nickNameOr(userNk);
        AjaxResult result = AjaxResult.success();
        result.put("liked", wxUserLikeService.isLiked(userNk, type, id));
        return result;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam("userNk") String userNk,
                              @RequestParam(value = "type", defaultValue = "dish") String type)
    {
        userNk = WxUserContext.nickNameOr(userNk);
        TableDataInfo table = new TableDataInfo();
        table.setCode(200);
        table.setMsg("查询成功");
        if (StringUtils.isEmpty(userNk))
        {
            table.setRows(new ArrayList<>());
            table.setTotal(0);
            return table;
        }
        startPage();
        List<WxUserLike> likes = wxUserLikeService.selectUserLikes(userNk, type);
        long total = new PageInfo<>(likes).getTotal();
        List<Object> rows = new ArrayList<>();
        for (WxUserLike like : likes)
        {
            if ("food".equalsIgnoreCase(type))
            {
                WxFood food = wxFoodService.selectWxFoodByFoodId(like.getItemId());
                if (food != null)
                {
                    rows.add(food);
                }
            }
            else if ("dish".equalsIgnoreCase(type))
            {
                WxDish dish = wxDishService.selectWxDishByDishId(like.getItemId());
                if (dish != null)
                {
                    rows.add(dish);
                }
            }
        }
        table.setRows(rows);
        table.setTotal(total);
        return table;
    }
}
