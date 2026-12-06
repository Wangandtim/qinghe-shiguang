package com.ruoyi.jkys.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxBannerMapper;
import com.ruoyi.jkys.domain.WxBanner;
import com.ruoyi.jkys.service.IWxBannerService;

/**
 * 轮播图片Service业务层处理
 * 
 * @author sac
 * @date 2024-01-28
 */
@Service
public class WxBannerServiceImpl implements IWxBannerService 
{
    @Autowired
    private WxBannerMapper wxBannerMapper;

    /**
     * 查询轮播图片
     * 
     * @param bannerId 轮播图片主键
     * @return 轮播图片
     */
    @Override
    public WxBanner selectWxBannerByBannerId(Long bannerId)
    {
        return wxBannerMapper.selectWxBannerByBannerId(bannerId);
    }

    /**
     * 查询轮播图片列表
     * 
     * @param wxBanner 轮播图片
     * @return 轮播图片
     */
    @Override
    public List<WxBanner> selectWxBannerList(WxBanner wxBanner)
    {
        return wxBannerMapper.selectWxBannerList(wxBanner);
    }

    /**
     * 新增轮播图片
     * 
     * @param wxBanner 轮播图片
     * @return 结果
     */
    @Override
    public int insertWxBanner(WxBanner wxBanner)
    {
        wxBanner.setCreateTime(DateUtils.getNowDate());
        return wxBannerMapper.insertWxBanner(wxBanner);
    }

    /**
     * 修改轮播图片
     * 
     * @param wxBanner 轮播图片
     * @return 结果
     */
    @Override
    public int updateWxBanner(WxBanner wxBanner)
    {
        return wxBannerMapper.updateWxBanner(wxBanner);
    }

    /**
     * 批量删除轮播图片
     * 
     * @param bannerIds 需要删除的轮播图片主键
     * @return 结果
     */
    @Override
    public int deleteWxBannerByBannerIds(Long[] bannerIds)
    {
        return wxBannerMapper.deleteWxBannerByBannerIds(bannerIds);
    }

    /**
     * 删除轮播图片信息
     * 
     * @param bannerId 轮播图片主键
     * @return 结果
     */
    @Override
    public int deleteWxBannerByBannerId(Long bannerId)
    {
        return wxBannerMapper.deleteWxBannerByBannerId(bannerId);
    }
}
