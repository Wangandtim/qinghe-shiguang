package com.ruoyi.jkys.auth;

/** 通过令牌解析出的当前小程序用户。 */
public class WxPrincipal
{
    private final Long userId;
    private final String nickName;

    public WxPrincipal(Long userId, String nickName)
    {
        this.userId = userId;
        this.nickName = nickName;
    }

    public Long getUserId()
    {
        return userId;
    }

    public String getNickName()
    {
        return nickName;
    }
}
