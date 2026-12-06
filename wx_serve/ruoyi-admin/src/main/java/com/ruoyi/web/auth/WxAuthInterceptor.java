package com.ruoyi.web.auth;

import com.ruoyi.jkys.auth.WxPrincipal;
import com.ruoyi.jkys.auth.WxTokenService;
import com.ruoyi.jkys.auth.WxUserContext;
import java.nio.charset.StandardCharsets;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 个人数据接口的登录校验：/wxapi 下的记录、收藏、喜欢、资料、三餐等必须携带有效令牌。
 * 仅在 local profile + 开关打开 + 回环地址时，允许不带令牌访问，便于本机调试历史会话。
 */
public class WxAuthInterceptor implements HandlerInterceptor
{
    private static final String BEARER_PREFIX = "Bearer ";

    private final WxTokenService tokenService;
    private final Environment environment;
    private final boolean localExperienceEnabled;

    public WxAuthInterceptor(WxTokenService tokenService, Environment environment, boolean localExperienceEnabled)
    {
        this.tokenService = tokenService;
        this.environment = environment;
        this.localExperienceEnabled = localExperienceEnabled;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception
    {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()))
        {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX))
        {
            WxPrincipal principal = tokenService.verify(header.substring(BEARER_PREFIX.length()).trim());
            if (principal != null)
            {
                WxUserContext.set(principal);
                return true;
            }
            writeUnauthorized(response, "登录已失效，请重新登录");
            return false;
        }
        if (isLocalDebugRequest(request))
        {
            return true;
        }
        writeUnauthorized(response, "请先登录");
        return false;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
    {
        WxUserContext.clear();
    }

    private boolean isLocalDebugRequest(HttpServletRequest request)
    {
        if (!localExperienceEnabled || !environment.acceptsProfiles(Profiles.of("local")))
        {
            return false;
        }
        String address = request.getRemoteAddr();
        return "127.0.0.1".equals(address) || "::1".equals(address) || "0:0:0:0:0:0:0:1".equals(address);
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception
    {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":401,\"msg\":\"" + message + "\"}");
    }
}
