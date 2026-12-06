package com.ruoyi.jkys.service;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.jkys.auth.WxTokenService;
import com.ruoyi.jkys.controller.WxLocalLoginController;
import com.ruoyi.jkys.controller.WxLoginControlller;
import com.ruoyi.jkys.domain.WxUser;
import com.ruoyi.jkys.utils.WxHttpUtil;
import java.lang.reflect.Proxy;
import java.util.*;
import javax.servlet.http.HttpServletRequest;
import org.junit.Before;
import org.junit.Test;
import org.springframework.core.env.StandardEnvironment;
import static org.junit.Assert.*;

public class WxMiniLoginServiceTest {
    private final Map<String, WxUser> users = new HashMap<>();
    private final FakeHttp http = new FakeHttp();
    private final WxTokenService tokenService = new WxTokenService("test-secret");
    private IWxUserService userService;
    private WxMiniLoginService service;

    @Before
    public void setup() {
        userService = (IWxUserService) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{IWxUserService.class}, (proxy, method, args) -> {
                    WxUser user = (WxUser) args[0];
                    if ("selectWxUserList".equals(method.getName())) {
                        WxUser existing = users.get(user.getOpenId());
                        return existing == null ? Collections.emptyList() : Collections.singletonList(existing);
                    }
                    if ("insertWxUser".equals(method.getName())) {
                        user.setUserId((long) users.size() + 1);
                        users.put(user.getOpenId(), user);
                        return 1;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
        service = new WxMiniLoginService(userService, http, "wx-test", "test-secret");
        http.result.put("openid", "openid-1");
        http.result.put("session_key", "session-secret");
    }

    @Test
    public void successfulCodeLoginCreatesStableAccountWithoutReturningSessionSecrets() {
        AjaxResult first = service.wechatLogin("code-1", "wx-test");
        assertEquals(200, first.get("code"));
        assertEquals("code-1", http.params.get("js_code"));
        assertEquals("authorization_code", http.params.get("grant_type"));
        assertEquals("wechat", data(first).get("loginMode"));
        assertFalse(data(first).containsKey("openid"));
        assertFalse(first.toString().contains("session-secret"));
        assertEquals(data(first).get("userId"), data(service.wechatLogin("code-2", "wx-test")).get("userId"));
        assertEquals(1, users.size());
    }

    @Test
    public void existingAccountKeepsNicknameUsedByItsRecords() {
        WxUser existing = new WxUser();
        existing.setUserId(99L);
        existing.setOpenId("openid-1");
        existing.setNickName("原有昵称");
        users.put(existing.getOpenId(), existing);
        assertEquals("原有昵称", data(service.wechatLogin("code", "wx-test")).get("nickName"));
    }

    @Test
    public void missingCredentialsAndMismatchedAppIdNeverReachWeChat() {
        assertEquals(503, new WxMiniLoginService(userService, http, "", "").wechatLogin("code", "wx-test").get("code"));
        assertEquals(400, service.wechatLogin("code", "wrong-app").get("code"));
        assertEquals(400, service.wechatLogin("", "wx-test").get("code"));
        assertEquals(0, http.calls);
        assertTrue(users.isEmpty());
    }

    @Test
    public void bothOpenIdAndSessionKeyAreRequired() {
        http.result.remove("session_key");
        assertEquals(502, service.wechatLogin("code", "wx-test").get("code"));
        http.result.clear();
        http.result.put("session_key", "key");
        assertEquals(502, service.wechatLogin("code", "wx-test").get("code"));
        assertTrue(users.isEmpty());
    }

    @Test
    public void expiredCodesAndUpstreamFailuresCannotCreateAccounts() {
        http.result.clear();
        http.result.put("errcode", "40163");
        assertEquals(400, service.wechatLogin("code", "wx-test").get("code"));
        http.fail = true;
        AjaxResult failed = service.wechatLogin("code", "wx-test");
        assertEquals(502, failed.get("code"));
        assertFalse(failed.toString().contains("test-secret"));
        assertTrue(users.isEmpty());
    }

    @Test
    public void localExperienceReusesASeparatePersistentAccount() {
        AjaxResult first = service.localExperienceLogin();
        assertEquals("local", data(first).get("loginMode"));
        assertEquals("青禾体验同学", data(first).get("nickName"));
        assertEquals(data(first).get("userId"), data(service.localExperienceLogin()).get("userId"));
        assertEquals(0, http.calls);
        AjaxResult wechat = service.wechatLogin("code", "wx-test");
        assertNotEquals(data(first).get("userId"), data(wechat).get("userId"));
    }

    @Test
    public void localEndpointRejectsNonLoopbackClientsEvenWithForwardedHeaders() {
        AjaxResult result = new WxLocalLoginController(service, tokenService).login(request("192.168.1.2"));
        assertEquals(403, result.get("code"));
        assertTrue(users.isEmpty());
        assertEquals(200, new WxLocalLoginController(service, tokenService).login(request("127.0.0.1")).get("code"));
    }

    @Test
    public void localOptionRequiresLocalProfileFeatureFlagAndLoopback() {
        StandardEnvironment environment = new StandardEnvironment();
        environment.setActiveProfiles("druid");
        WxLoginControlller controller = new WxLoginControlller(service, environment, true, tokenService);
        assertEquals(false, data(controller.configuration(request("127.0.0.1"))).get("localExperienceEnabled"));
        environment.setActiveProfiles("druid", "local");
        assertEquals(true, data(controller.configuration(request("127.0.0.1"))).get("localExperienceEnabled"));
        assertEquals(false, data(controller.configuration(request("192.168.1.2"))).get("localExperienceEnabled"));
        assertEquals(false, data(new WxLoginControlller(service, environment, false, tokenService)
                .configuration(request("127.0.0.1"))).get("localExperienceEnabled"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> data(AjaxResult result) { return (Map<String, Object>) result.get("data"); }

    private HttpServletRequest request(String address) {
        return (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HttpServletRequest.class}, (proxy, method, args) -> {
                    if ("getRemoteAddr".equals(method.getName())) return address;
                    if ("getHeader".equals(method.getName())) return "127.0.0.1";
                    return null;
                });
    }

    private static class FakeHttp extends WxHttpUtil {
        Map<String, String> result = new HashMap<>(), params;
        int calls;
        boolean fail;
        @Override
        public Map<String, String> getWxOpenIdAndSkey(String url, Map<String, String> params) throws Exception {
            this.params = params;
            calls++;
            if (fail) throw new Exception("URL containing test-secret");
            return result;
        }
    }
}
