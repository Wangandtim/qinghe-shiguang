package com.ruoyi.jkys.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.jkys.mapper.WxUserMapper;
import com.ruoyi.jkys.domain.WxUser;
import com.ruoyi.jkys.service.IWxUserService;

/**
 * 用户信息Service业务层处理
 * 
 * @author sac
 * @date 2024-01-28
 */
@Service
public class WxUserServiceImpl implements IWxUserService 
{
    @Autowired
    private WxUserMapper wxUserMapper;

    /**
     * 查询用户信息
     * 
     * @param userId 用户信息主键
     * @return 用户信息
     */
    @Override
    public WxUser selectWxUserByUserId(Long userId)
    {
        return wxUserMapper.selectWxUserByUserId(userId);
    }

    /**
     * 查询用户信息列表
     * 
     * @param wxUser 用户信息
     * @return 用户信息
     */
    @Override
    public List<WxUser> selectWxUserList(WxUser wxUser)
    {
        return wxUserMapper.selectWxUserList(wxUser);
    }

    /**
     * 新增用户信息
     * 
     * @param wxUser 用户信息
     * @return 结果
     */
    @Override
    public int insertWxUser(WxUser wxUser)
    {
        return wxUserMapper.insertWxUser(wxUser);
    }

    /**
     * 修改用户信息
     * 
     * @param wxUser 用户信息
     * @return 结果
     */
    @Override
    public int updateWxUser(WxUser wxUser)
    {
        return wxUserMapper.updateWxUser(wxUser);
    }

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的用户信息主键
     * @return 结果
     */
    @Override
    public int deleteWxUserByUserIds(Long[] userIds)
    {
        return wxUserMapper.deleteWxUserByUserIds(userIds);
    }

    /**
     * 删除用户信息信息
     * 
     * @param userId 用户信息主键
     * @return 结果
     */
    @Override
    public int deleteWxUserByUserId(Long userId)
    {
        return wxUserMapper.deleteWxUserByUserId(userId);
    }
}
