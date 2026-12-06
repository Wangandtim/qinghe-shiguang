package com.ruoyi.jkys.auth;

/** 保存当前请求解析出的用户，请求结束后由拦截器清理。 */
public final class WxUserContext
{
    private static final ThreadLocal<WxPrincipal> HOLDER = new ThreadLocal<>();

    private WxUserContext()
    {
    }

    public static void set(WxPrincipal principal)
    {
        HOLDER.set(principal);
    }

    public static WxPrincipal get()
    {
        return HOLDER.get();
    }

    /** 令牌身份优先，未解析到身份时才回退到请求参数（仅本地调试会走到这里）。 */
    public static String nickNameOr(String fallback)
    {
        WxPrincipal principal = HOLDER.get();
        if (principal != null && principal.getNickName() != null && !principal.getNickName().isEmpty())
        {
            return principal.getNickName();
        }
        return fallback;
    }

    public static void clear()
    {
        HOLDER.remove();
    }
}
