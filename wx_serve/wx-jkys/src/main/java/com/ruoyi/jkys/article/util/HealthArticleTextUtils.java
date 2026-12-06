package com.ruoyi.jkys.article.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 文章文本清洗、检索词校验和确定性种子工具。
 */
public final class HealthArticleTextUtils
{
    private static final Pattern CONTROL = Pattern.compile("\\p{Cntrl}");
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private HealthArticleTextUtils()
    {
    }

    /**
     * 去除控制字符、压缩空白，并校验 2-60 个字符；不合法返回 null。
     */
    public static String normalizeQuery(String value)
    {
        if (value == null)
        {
            return null;
        }
        String cleaned = CONTROL.matcher(value).replaceAll(" ");
        cleaned = WHITESPACE.matcher(cleaned).replaceAll(" ").trim();
        int length = cleaned.codePointCount(0, cleaned.length());
        if (length < 2 || length > 60)
        {
            return null;
        }
        return cleaned;
    }

    /**
     * 清洗 nonce/tag 等短参数，去掉控制字符并限制长度。
     */
    public static String sanitizeToken(String value, int maxLength)
    {
        if (value == null)
        {
            return "";
        }
        String cleaned = CONTROL.matcher(value).replaceAll("").trim();
        return truncate(cleaned, maxLength);
    }

    /**
     * 去除 HTML 标签、常见实体并压缩空白。
     */
    public static String cleanText(String value)
    {
        if (value == null)
        {
            return "";
        }
        String text = value
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
        text = HTML_TAG.matcher(text).replaceAll(" ");
        return WHITESPACE.matcher(text).replaceAll(" ").trim();
    }

    /**
     * 按 Unicode 字符截断，超长时保留 maxLength-1 个字符并追加省略号，结果不超过 maxLength。
     */
    public static String truncate(String value, int maxLength)
    {
        if (value == null || maxLength <= 0)
        {
            return "";
        }
        int length = value.codePointCount(0, value.length());
        if (length <= maxLength)
        {
            return value;
        }
        if (maxLength == 1)
        {
            return "…";
        }
        int end = value.offsetByCodePoints(0, maxLength - 1);
        return value.substring(0, end) + "…";
    }

    /**
     * 作者只保留前 3 位，超过则追加 et al.
     */
    public static String formatAuthors(String authorString)
    {
        String cleaned = cleanText(authorString);
        if (cleaned.isEmpty())
        {
            return "";
        }
        String[] parts = cleaned.split(",");
        List<String> names = new ArrayList<>();
        for (String part : parts)
        {
            String name = part.trim();
            if (!name.isEmpty())
            {
                names.add(name);
            }
        }
        if (names.size() <= 3)
        {
            return String.join(", ", names);
        }
        return String.join(", ", names.subList(0, 3)) + " et al.";
    }

    /**
     * DOI 优先，否则使用 Europe PMC 文章链接。
     */
    public static String buildSourceUrl(String doi, String source, String id)
    {
        if (doi != null && !doi.trim().isEmpty())
        {
            return "https://doi.org/" + doi.trim();
        }
        if (source != null && !source.trim().isEmpty() && id != null && !id.trim().isEmpty())
        {
            return "https://europepmc.org/article/" + source.trim() + "/" + id.trim();
        }
        return "";
    }

    /**
     * 使用 SHA-256 生成稳定的 long 种子，避免不同 JVM 的 hashCode 差异。
     */
    public static long deterministicSeed(String value)
    {
        try
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest((value == null ? "" : value).getBytes(StandardCharsets.UTF_8));
            long seed = 0L;
            for (int i = 0; i < 8; i++)
            {
                seed = (seed << 8) | (bytes[i] & 0xffL);
            }
            return seed;
        }
        catch (Exception ex)
        {
            return value == null ? 0L : value.hashCode();
        }
    }
}
