package com.ruoyi.jkys.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.jkys.auth.WxTokenService;
import com.ruoyi.jkys.service.WxMiniLoginService;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wxapi")
public class WxLoginControlller {
    private final WxMiniLoginService loginService;
    private final Environment environment;
    private final boolean localExperienceEnabled;
    private final WxTokenService tokenService;

    public WxLoginControlller(WxMiniLoginService loginService, Environment environment,
            @Value("${wechat.local-experience-enabled:false}") boolean localExperienceEnabled,
            WxTokenService tokenService) {
        this.loginService = loginService;
        this.environment = environment;
        this.localExperienceEnabled = localExperienceEnabled;
        this.tokenService = tokenService;
    }

    @GetMapping("/login/config")
    public AjaxResult configuration(HttpServletRequest request) {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("wechatConfigured", loginService.isWechatConfigured());
        config.put("appId", loginService.getAppId());
        config.put("localExperienceEnabled", localExperienceEnabled
                && environment.acceptsProfiles(Profiles.of("local")) && isLoopback(request));
        return AjaxResult.success(config);
    }

    @PostMapping("/login")
    public AjaxResult wxLogin(@RequestParam(value = "code", defaultValue = "") String code,
            @RequestParam(value = "appId", defaultValue = "") String appId) {
        return attachToken(loginService.wechatLogin(code, appId));
    }

    /** 登录成功后下发访问令牌，前端在个人数据接口上以 Authorization: Bearer 携带。 */
    @SuppressWarnings("unchecked")
    private AjaxResult attachToken(AjaxResult result) {
        if (result == null || !Integer.valueOf(200).equals(result.get("code"))) {
            return result;
        }
        Object data = result.get("data");
        if (!(data instanceof Map)) {
            return result;
        }
        Map<String, Object> profile = (Map<String, Object>) data;
        Object userId = profile.get("userId");
        Object nickName = profile.get("nickName");
        if (userId == null || nickName == null) {
            return result;
        }
        profile.put("token", tokenService.issue(Long.valueOf(String.valueOf(userId)), String.valueOf(nickName)));
        return result;
    }

    static boolean isLoopback(HttpServletRequest request) {
        String address = request.getRemoteAddr();
        return "127.0.0.1".equals(address) || "::1".equals(address)
                || "0:0:0:0:0:0:0:1".equals(address);
    }
}
