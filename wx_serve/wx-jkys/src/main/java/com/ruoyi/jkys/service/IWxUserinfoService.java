package com.ruoyi.jkys.service;

import java.util.List;

import com.ruoyi.jkys.domain.WxUserinfo;

/**
 * 用户信息Service接口
 *
 * @author sac
 * @date 2024-02-03
 */
public interface IWxUserinfoService {
    /**
     * 查询用户信息
     *
     * @param userId 用户信息主键
     * @return 用户信息
     */
    public WxUserinfo selectWxUserinfoByUserId(Long userId);

    /**
     * 查询用户信息列表
     *
     * @param wxUserinfo 用户信息
     * @return 用户信息集合
     */
    public List<WxUserinfo> selectWxUserinfoList(WxUserinfo wxUserinfo);

    /**
     * 新增用户信息
     *
     * @param wxUserinfo 用户信息
     * @return 结果
     */
    public int insertWxUserinfo(WxUserinfo wxUserinfo);

    /**
     * 修改用户信息
     *
     * @param wxUserinfo 用户信息
     * @return 结果
     */
    public int updateWxUserinfo(WxUserinfo wxUserinfo);

    /**
     * 更新用户资料 v2 字段（允许把忌口清空）
     *
     * @param wxUserinfo 用户信息
     * @return 结果
     */
    public int updateWxUserinfoProfile(WxUserinfo wxUserinfo);

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户信息主键集合
     * @return 结果
     */
    public int deleteWxUserinfoByUserIds(Long[] userIds);

    /**
     * 删除用户信息信息
     *
     * @param userId 用户信息主键
     * @return 结果
     */
    public int deleteWxUserinfoByUserId(Long userId);

    /**
     * 根据用户的昵称查找用户
     *
     * @param userNk
     * @return
     */
    public WxUserinfo selectWxUserinfoByUserNk(String userNk);
}
