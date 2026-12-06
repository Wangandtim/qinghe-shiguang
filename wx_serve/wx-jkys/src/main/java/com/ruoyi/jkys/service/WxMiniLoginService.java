package com.ruoyi.jkys.service;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.jkys.domain.WxUser;
import com.ruoyi.jkys.utils.WxHttpUtil;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

@Service
public class WxMiniLoginService {
    private static final String AUTH_URL = "https://api.weixin.qq.com/sns/jscode2session?appid={appid}&secret={secret}&js_code={js_code}&grant_type={grant_type}";
    private final IWxUserService userService;
    private final WxHttpUtil http;
    private final String appId;
    private final String appSecret;

    public WxMiniLoginService(IWxUserService userService, WxHttpUtil http,
            @Value("${wechat.app-id:}") String appId, @Value("${wechat.app-secret:}") String appSecret) {
        this.userService = userService;
        this.http = http;
        this.appId = appId.trim();
        this.appSecret = appSecret.trim();
    }

    public boolean isWechatConfigured() {
        return StringUtils.isNotBlank(appId) && StringUtils.isNotBlank(appSecret);
    }

    public String getAppId() {
        return appId;
    }

    public AjaxResult wechatLogin(String code, String clientAppId) {
        if (!isWechatConfigured()) {
            return AjaxResult.error(503, "微信登录尚未配置，请在后端配置同一小程序的 AppID 和 AppSecret");
        }
        if (!appId.equals(clientAppId)) {
            return AjaxResult.error(400, "当前小程序 AppID 与后端配置不一致，请检查预览项目和后端配置");
        }
        if (StringUtils.isBlank(code)) {
            return AjaxResult.error(400, "未取得微信登录凭证，请重新点击登录");
        }
        Map<String, String> params = new HashMap<>();
        params.put("appid", appId);
        params.put("secret", appSecret);
        params.put("js_code", code);
        params.put("grant_type", "authorization_code");
        Map<String, String> session;
        try {
            session = http.getWxOpenIdAndSkey(AUTH_URL, params);
        } catch (Exception ex) {
            // Exceptions may contain the request URL with AppSecret; never expose them.
            return AjaxResult.error(502, "暂时无法连接微信登录服务，请稍后重试");
        }
        if (session == null) {
            return AjaxResult.error(502, "微信登录服务返回异常，请稍后重试");
        }
        String error = session.get("errcode");
        if (StringUtils.isNotBlank(error) && !"0".equals(error)) {
            if ("40013".equals(error) || "40125".equals(error)) {
                return AjaxResult.error(503, "微信 AppID 或 AppSecret 配置无效，请检查后端配置");
            }
            if ("40029".equals(error) || "40163".equals(error)) {
                return AjaxResult.error(400, "微信登录凭证已失效，请重新点击登录");
            }
            return AjaxResult.error(502, "微信暂未完成登录（错误码 " + error + "），请稍后重试");
        }
        if (StringUtils.isBlank(session.get("openid")) || StringUtils.isBlank(session.get("session_key"))) {
            return AjaxResult.error(502, "微信登录服务返回异常，请稍后重试");
        }
        String suffix = DigestUtils.md5DigestAsHex(session.get("openid").getBytes(StandardCharsets.UTF_8)).substring(0, 12);
        return loginUser(session.get("openid"), "禾友" + suffix, "wechat");
    }

    public AjaxResult localExperienceLogin() {
        return loginUser("local-experience-qinghe-v1", "青禾体验同学", "local");
    }

    // Nickname is the existing project's data key; retain it when the account already exists.
    private synchronized AjaxResult loginUser(String openId, String defaultName, String mode) {
        WxUser query = new WxUser();
        query.setOpenId(openId);
        List<WxUser> users = userService.selectWxUserList(query);
        WxUser user;
        if (users.isEmpty()) {
            user = new WxUser();
            user.setOpenId(openId);
            user.setNickName(defaultName);
            user.setAvatarUrl("");
            if (userService.insertWxUser(user) != 1) {
                return AjaxResult.error("创建账号失败，请稍后重试");
            }
        } else {
            user = users.get(0);
        }
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("userId", user.getUserId());
        profile.put("nickName", user.getNickName());
        profile.put("avatarUrl", StringUtils.defaultString(user.getAvatarUrl()));
        profile.put("loginMode", mode);
        return AjaxResult.success(profile);
    }
}
