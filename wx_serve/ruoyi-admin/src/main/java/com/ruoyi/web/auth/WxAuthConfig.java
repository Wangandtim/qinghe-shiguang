package com.ruoyi.web.auth;

import com.ruoyi.jkys.auth.WxTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** 只保护个人数据相关接口；食材、菜品、文章、推荐等公开内容不受影响。 */
@Configuration
public class WxAuthConfig implements WebMvcConfigurer
{
    private final WxTokenService tokenService;
    private final Environment environment;
    private final boolean localExperienceEnabled;

    public WxAuthConfig(WxTokenService tokenService, Environment environment,
            @Value("${wechat.local-experience-enabled:false}") boolean localExperienceEnabled)
    {
        this.tokenService = tokenService;
        this.environment = environment;
        this.localExperienceEnabled = localExperienceEnabled;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry)
    {
        registry.addInterceptor(new WxAuthInterceptor(tokenService, environment, localExperienceEnabled))
                .addPathPatterns(
                        "/wxapi/record/**",
                        "/wxapi/coll/**",
                        "/wxapi/like/**",
                        "/wxapi/userinfo/**",
                        "/wxapi/user/**",
                        "/wxapi/meal/**",
                        "/wxapi/plan/**");
    }
}
