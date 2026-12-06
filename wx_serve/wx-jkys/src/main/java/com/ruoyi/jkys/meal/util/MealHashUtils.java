package com.ruoyi.jkys.meal.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 稳定哈希工具，保证同一天同用户同 nonce 的餐单稳定。
 */
public final class MealHashUtils
{
    private MealHashUtils()
    {
    }

    public static long hash(String value)
    {
        String safe = value == null ? "" : value;
        try
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(safe.getBytes(StandardCharsets.UTF_8));
            long result = 0L;
            for (int i = 0; i < 8; i++)
            {
                result = (result << 8) | (bytes[i] & 0xffL);
            }
            return result;
        }
        catch (Exception ex)
        {
            return safe.hashCode();
        }
    }
}
