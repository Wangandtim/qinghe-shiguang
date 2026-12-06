package com.ruoyi.jkys.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.jkys.domain.RecommendPage;
import com.ruoyi.jkys.domain.RecommendTableResponse;
import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.domain.WxFood;
import com.ruoyi.jkys.service.IWxDishRecommendService;
import com.ruoyi.jkys.service.IWxRecommendService;

/**
 * 菜品/食物个性化推荐 Controller
 */
@RestController
@RequestMapping("/wxapi/recommend")
public class WxDishRecommendController extends BaseController
{
    @Autowired
    private IWxDishRecommendService wxDishRecommendService;

    @Autowired
    private IWxRecommendService wxRecommendService;

    @GetMapping("/dishes/{dishId}")
    public AjaxResult similarDishes(@PathVariable("dishId") Long dishId,
                                    @RequestParam(value = "limit", defaultValue = "6") int limit,
                                    @RequestParam(value = "userNk", required = false) String userNk)
    {
        List<WxDish> dishes = wxDishRecommendService.recommendSimilarDishes(dishId, userNk, limit);
        return success(dishes);
    }

    @GetMapping("/dishes/for-you")
    public TableDataInfo dishesForYou(@RequestParam("userNk") String userNk,
                                      @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                                      @RequestParam(value = "pageSize", defaultValue = "10") int pageSize)
    {
        return toTable(wxDishRecommendService.recommendDishesForYou(userNk, pageNum, pageSize));
    }

    @GetMapping("/foods/for-you")
    public TableDataInfo foodsForYou(@RequestParam("userNk") String userNk,
                                     @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                                     @RequestParam(value = "pageSize", defaultValue = "10") int pageSize)
    {
        return toTable(wxRecommendService.recommendFoodsForYou(userNk, pageNum, pageSize));
    }

    private RecommendTableResponse toTable(RecommendPage<?> page)
    {
        RecommendTableResponse table = new RecommendTableResponse();
        table.setCode(200);
        table.setMsg("查询成功");
        table.setRows(page.getRows());
        table.setTotal(page.getTotal());
        table.setPersonalized(page.isPersonalized());
        return table;
    }
}
