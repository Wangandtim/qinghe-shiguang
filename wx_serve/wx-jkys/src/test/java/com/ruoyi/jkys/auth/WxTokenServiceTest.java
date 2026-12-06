package com.ruoyi.jkys.auth;

import org.junit.Test;
import static org.junit.Assert.*;

public class WxTokenServiceTest {
    private final WxTokenService service = new WxTokenService("unit-test-secret");

    @Test
    public void issuedTokenResolvesToTheSameUser() {
        String token = service.issue(7L, "禾友abc123");
        WxPrincipal principal = service.verify(token);
        assertNotNull(principal);
        assertEquals(Long.valueOf(7L), principal.getUserId());
        assertEquals("禾友abc123", principal.getNickName());
    }

    @Test
    public void tamperedOrForeignTokenIsRejected() {
        String token = service.issue(7L, "禾友abc123");
        assertNull(service.verify(token + "x"));
        assertNull(service.verify("not-a-token"));
        assertNull(service.verify(""));
        assertNull(service.verify(null));
        assertNull(new WxTokenService("another-secret").verify(token));
    }

    @Test
    public void userContextPrefersTokenIdentity() {
        WxUserContext.set(new WxPrincipal(1L, "真实用户"));
        try {
            assertEquals("真实用户", WxUserContext.nickNameOr("伪造昵称"));
            assertEquals("真实用户", WxUserContext.nickNameOr(null));
        }
        finally {
            WxUserContext.clear();
        }
        assertEquals("伪造昵称", WxUserContext.nickNameOr("伪造昵称"));
    }
}
