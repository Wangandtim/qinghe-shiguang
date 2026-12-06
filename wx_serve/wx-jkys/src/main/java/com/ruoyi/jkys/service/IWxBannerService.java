package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.WxBanner;

/**
 * 轮播图片Service接口
 * 
 * @author sac
 * @date 2024-01-28
 */
public interface IWxBannerService 
{
    /**
     * 查询轮播图片
     * 
     * @param bannerId 轮播图片主键
     * @return 轮播图片
     */
    public WxBanner selectWxBannerByBannerId(Long bannerId);

    /**
     * 查询轮播图片列表
     * 
     * @param wxBanner 轮播图片
     * @return 轮播图片集合
     */
    public List<WxBanner> selectWxBannerList(WxBanner wxBanner);

    /**
     * 新增轮播图片
     * 
     * @param wxBanner 轮播图片
     * @return 结果
     */
    public int insertWxBanner(WxBanner wxBanner);

    /**
     * 修改轮播图片
     * 
     * @param wxBanner 轮播图片
     * @return 结果
     */
    public int updateWxBanner(WxBanner wxBanner);

    /**
     * 批量删除轮播图片
     * 
     * @param bannerIds 需要删除的轮播图片主键集合
     * @return 结果
     */
    public int deleteWxBannerByBannerIds(Long[] bannerIds);

    /**
     * 删除轮播图片信息
     * 
     * @param bannerId 轮播图片主键
     * @return 结果
     */
    public int deleteWxBannerByBannerId(Long bannerId);
}
