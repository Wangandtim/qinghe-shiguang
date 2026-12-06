package com.ruoyi.jkys.mapper;

import java.util.List;
import com.ruoyi.jkys.domain.WxUser;

/**
 * 用户信息Mapper接口
 * 
 * @author sac
 * @date 2024-01-28
 */
public interface WxUserMapper 
{
    /**
     * 查询用户信息
     * 
     * @param userId 用户信息主键
     * @return 用户信息
     */
    public WxUser selectWxUserByUserId(Long userId);

    /**
     * 查询用户信息列表
     * 
     * @param wxUser 用户信息
     * @return 用户信息集合
     */
    public List<WxUser> selectWxUserList(WxUser wxUser);

    /**
     * 新增用户信息
     * 
     * @param wxUser 用户信息
     * @return 结果
     */
    public int insertWxUser(WxUser wxUser);

    /**
     * 修改用户信息
     * 
     * @param wxUser 用户信息
     * @return 结果
     */
    public int updateWxUser(WxUser wxUser);

    /**
     * 删除用户信息
     * 
     * @param userId 用户信息主键
     * @return 结果
     */
    public int deleteWxUserByUserId(Long userId);

    /**
     * 批量删除用户信息
     * 
     * @param userIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWxUserByUserIds(Long[] userIds);
}
