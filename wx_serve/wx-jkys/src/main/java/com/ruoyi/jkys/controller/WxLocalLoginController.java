package com.ruoyi.jkys.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.jkys.auth.WxTokenService;
import com.ruoyi.jkys.service.WxMiniLoginService;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Explicit local development account; never used as a WeChat authentication fallback. */
@Profile("local")
@ConditionalOnProperty(name = "wechat.local-experience-enabled", havingValue = "true")
@RestController
public class WxLocalLoginController {
    private final WxMiniLoginService loginService;
    private final WxTokenService tokenService;

    public WxLocalLoginController(WxMiniLoginService loginService, WxTokenService tokenService) {
        this.loginService = loginService;
        this.tokenService = tokenService;
    }

    @PostMapping("/wxapi/login/local")
    @SuppressWarnings("unchecked")
    public AjaxResult login(HttpServletRequest request) {
        if (!WxLoginControlller.isLoopback(request)) {
            return AjaxResult.error(403, "本地体验仅限本机开发环境");
        }
        AjaxResult result = loginService.localExperienceLogin();
        if (result != null && Integer.valueOf(200).equals(result.get("code"))
                && result.get("data") instanceof Map) {
            Map<String, Object> profile = (Map<String, Object>) result.get("data");
            Object userId = profile.get("userId");
            Object nickName = profile.get("nickName");
            if (userId != null && nickName != null) {
                profile.put("token", tokenService.issue(Long.valueOf(String.valueOf(userId)), String.valueOf(nickName)));
            }
        }
        return result;
    }
}
