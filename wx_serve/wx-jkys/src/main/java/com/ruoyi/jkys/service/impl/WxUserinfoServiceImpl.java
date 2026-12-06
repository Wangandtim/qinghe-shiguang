package com.ruoyi.jkys.service.impl;

import java.util.List;

import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxUserinfoMapper;
import com.ruoyi.jkys.domain.WxUserinfo;
import com.ruoyi.jkys.service.IWxUserinfoService;

/**
 * 用户信息Service业务层处理
 *
 * @author sac
 * @date 2024-02-03
 */
@Service
public class WxUserinfoServiceImpl implements IWxUserinfoService {
    @Autowired
    private WxUserinfoMapper wxUserinfoMapper;

    /**
     * 查询用户信息
     *
     * @param userId 用户信息主键
     * @return 用户信息
     */
    @Override
    public WxUserinfo selectWxUserinfoByUserId(Long userId) {
        return wxUserinfoMapper.selectWxUserinfoByUserId(userId);
    }

    /**
     * 查询用户信息列表
     *
     * @param wxUserinfo 用户信息
     * @return 用户信息
     */
    @Override
    public List<WxUserinfo> selectWxUserinfoList(WxUserinfo wxUserinfo) {
        return wxUserinfoMapper.selectWxUserinfoList(wxUserinfo);
    }

    /**
     * 新增用户信息
     *
     * @param wxUserinfo 用户信息
     * @return 结果
     */
    @Override
    public int insertWxUserinfo(WxUserinfo wxUserinfo) {
        wxUserinfo.setCreateTime(DateUtils.getNowDate());
        return wxUserinfoMapper.insertWxUserinfo(wxUserinfo);
    }

    /**
     * 修改用户信息
     *
     * @param wxUserinfo 用户信息
     * @return 结果
     */
    @Override
    public int updateWxUserinfo(WxUserinfo wxUserinfo) {
        return wxUserinfoMapper.updateWxUserinfo(wxUserinfo);
    }

    @Override
    public int updateWxUserinfoProfile(WxUserinfo wxUserinfo) {
        return wxUserinfoMapper.updateWxUserinfoProfile(wxUserinfo);
    }

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户信息主键
     * @return 结果
     */
    @Override
    public int deleteWxUserinfoByUserIds(Long[] userIds) {
        return wxUserinfoMapper.deleteWxUserinfoByUserIds(userIds);
    }

    /**
     * 删除用户信息信息
     *
     * @param userId 用户信息主键
     * @return 结果
     */
    @Override
    public int deleteWxUserinfoByUserId(Long userId) {
        return wxUserinfoMapper.deleteWxUserinfoByUserId(userId);
    }

    @Override
    public WxUserinfo selectWxUserinfoByUserNk(String userNk) {
        return wxUserinfoMapper.selectWxUserinfoByUserNk(userNk);
    }

}
