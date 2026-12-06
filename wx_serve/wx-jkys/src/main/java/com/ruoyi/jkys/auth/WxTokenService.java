package com.ruoyi.jkys.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 小程序访问令牌：HMAC-SHA256 签名，绑定 userId 与昵称，默认 7 天有效。
 * 令牌只用于确认“这是哪个用户”，不承载微信 session_key 等敏感信息。
 */
@Component
public class WxTokenService
{
    private static final long TTL_MILLIS = 7L * 24 * 60 * 60 * 1000;
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final byte[] secret;

    public WxTokenService(@Value("${token.secret:}") String secret)
    {
        this.secret = (secret == null ? "" : secret).getBytes(StandardCharsets.UTF_8);
    }

    public String issue(Long userId, String nickName)
    {
        if (userId == null || nickName == null || nickName.isEmpty())
        {
            return "";
        }
        long expiresAt = System.currentTimeMillis() + TTL_MILLIS;
        String encodedName = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(nickName.getBytes(StandardCharsets.UTF_8));
        String payload = userId + "|" + encodedName + "|" + expiresAt;
        return encode(payload) + "." + encode(sign(payload));
    }

    public WxPrincipal verify(String token)
    {
        if (token == null || token.isEmpty())
        {
            return null;
        }
        int separator = token.indexOf('.');
        if (separator <= 0 || separator >= token.length() - 1)
        {
            return null;
        }
        String payload;
        byte[] signature;
        try
        {
            payload = new String(Base64.getUrlDecoder().decode(token.substring(0, separator)), StandardCharsets.UTF_8);
            signature = Base64.getUrlDecoder().decode(token.substring(separator + 1));
        }
        catch (IllegalArgumentException ex)
        {
            return null;
        }
        if (!MessageDigest.isEqual(sign(payload), signature))
        {
            return null;
        }
        String[] parts = payload.split("\\|", -1);
        if (parts.length != 3)
        {
            return null;
        }
        try
        {
            long expiresAt = Long.parseLong(parts[2]);
            if (expiresAt < System.currentTimeMillis())
            {
                return null;
            }
            Long userId = Long.valueOf(parts[0]);
            String nickName = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            return nickName.isEmpty() ? null : new WxPrincipal(userId, nickName);
        }
        catch (RuntimeException ex)
        {
            return null;
        }
    }

    private byte[] sign(String payload)
    {
        try
        {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        }
        catch (Exception ex)
        {
            throw new IllegalStateException("无法生成访问令牌", ex);
        }
    }

    private String encode(byte[] value)
    {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private String encode(String value)
    {
        return encode(value.getBytes(StandardCharsets.UTF_8));
    }
}
