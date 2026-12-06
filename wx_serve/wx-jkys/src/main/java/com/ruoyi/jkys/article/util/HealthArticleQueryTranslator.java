package com.ruoyi.jkys.article.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 中文健康/营养检索词到英文医学检索词的轻量映射。
 *
 * <p>Europe PMC 以英文文献为主，纯中文关键词（如“膳食纤维”）只能匹配到少量中文题录，
 * 直接检索会返回不相关结果。这里用一张常见营养/健康术语表，把中文查询扩展为
 * “中文 OR 英文”的分组，再按 AND 组合，既保留中文命中，又能召回英文权威文献。</p>
 */
public final class HealthArticleQueryTranslator
{
    private static final int MAX_TERM_LENGTH = 6;

    private static final Map<String, String[]> TERMS = new LinkedHashMap<String, String[]>();

    static
    {
        put("膳食纤维", "dietary fiber", "dietary fibre");
        put("纤维", "fiber", "fibre");
        put("血糖", "blood glucose", "glycemia");
        put("糖尿病", "diabetes", "diabetic");
        put("胰岛素", "insulin");
        put("减脂", "weight loss", "fat loss");
        put("减重", "weight loss");
        put("肥胖", "obesity", "obese");
        put("超重", "overweight");
        put("蛋白质", "protein", "dietary protein");
        put("碳水", "carbohydrate");
        put("碳水化合物", "carbohydrate");
        put("脂肪", "fat", "dietary fat");
        put("热量", "calorie", "energy intake");
        put("胆固醇", "cholesterol");
        put("血脂", "blood lipids", "dyslipidemia");
        put("血压", "blood pressure");
        put("高血压", "hypertension");
        put("心血管", "cardiovascular");
        put("肠道菌群", "gut microbiota", "gut microbiome");
        put("益生菌", "probiotics");
        put("益生元", "prebiotics");
        put("钙", "calcium");
        put("铁", "iron");
        put("锌", "zinc");
        put("维生素D", "vitamin D");
        put("维生素C", "vitamin C");
        put("维生素", "vitamin");
        put("叶酸", "folate", "folic acid");
        put("睡眠", "sleep");
        put("运动", "exercise", "physical activity");
        put("早餐", "breakfast");
        put("钠", "sodium");
        put("盐", "salt", "sodium intake");
        put("添加糖", "added sugar");
        put("糖", "sugar");
        put("坚果", "nuts");
        put("乳制品", "dairy");
        put("牛奶", "milk");
        put("咖啡", "coffee", "caffeine");
        put("茶", "tea");
        put("酒精", "alcohol");
        put("抗氧化", "antioxidant");
        put("炎症", "inflammation");
        put("免疫力", "immunity", "immune");
        put("骨骼", "bone", "bone health");
        put("儿童", "children");
        put("老年", "older adults", "elderly");
        put("孕妇", "pregnancy", "pregnant women");
        put("素食", "vegetarian", "plant-based diet");
        put("地中海饮食", "Mediterranean diet");
        put("生酮", "ketogenic");
        put("间歇性禁食", "intermittent fasting");
        put("膳食指南", "dietary guidelines");
        put("营养", "nutrition");
        put("饮食", "diet", "dietary");
        put("食品安全", "food safety");
        put("肠道", "gut", "intestinal");
        put("肝脏", "liver");
        put("肾脏", "kidney");
        put("便秘", "constipation");
        put("贫血", "anemia");
        put("钙片", "calcium supplement");
        put("补剂", "supplement");
        put("素食者", "vegetarian");
        put("低GI", "low glycemic index", "low GI");
        put("GI", "glycemic index");
    }

    private HealthArticleQueryTranslator()
    {
    }

    private static void put(String zh, String... en)
    {
        TERMS.put(zh, en);
    }

    /**
     * 把用户查询扩展为 Europe PMC 查询片段；英文查询保持原样（整体加括号）。
     */
    public static String expand(String query)
    {
        if (query == null)
        {
            return "";
        }
        String cleaned = query.replace("\"", " ").trim();
        if (cleaned.isEmpty())
        {
            return "";
        }
        if (!containsHan(cleaned))
        {
            return "(" + cleaned + ")";
        }

        List<String> groups = new ArrayList<String>();
        for (String token : cleaned.split("\\s+"))
        {
            if (token.isEmpty())
            {
                continue;
            }
            if (!containsHan(token))
            {
                groups.add("(" + token + ")");
                continue;
            }
            collectTokenGroups(token, groups);
        }
        if (groups.isEmpty())
        {
            return "(" + cleaned + ")";
        }
        return String.join(" AND ", groups);
    }

    private static void collectTokenGroups(String token, List<String> groups)
    {
        StringBuilder literal = new StringBuilder();
        int index = 0;
        while (index < token.length())
        {
            int codePoint = token.codePointAt(index);
            int length = Character.charCount(codePoint);
            String match = null;
            if (isHan(codePoint))
            {
                match = longestMatch(token, index);
            }
            if (match != null)
            {
                flushLiteral(literal, groups);
                StringBuilder group = new StringBuilder("(");
                group.append('"').append(match).append('"');
                for (String en : TERMS.get(match))
                {
                    group.append(" OR \"").append(en).append('"');
                }
                group.append(')');
                groups.add(group.toString());
                index += match.length();
            }
            else
            {
                literal.appendCodePoint(codePoint);
                index += length;
            }
        }
        flushLiteral(literal, groups);
    }

    private static void flushLiteral(StringBuilder literal, List<String> groups)
    {
        if (literal.length() == 0)
        {
            return;
        }
        String text = literal.toString().trim();
        literal.setLength(0);
        if (!text.isEmpty())
        {
            groups.add("(\"" + text + "\")");
        }
    }

    private static String longestMatch(String token, int start)
    {
        int max = Math.min(MAX_TERM_LENGTH, token.codePointCount(start, token.length()));
        for (int length = max; length >= 1; length--)
        {
            int end = token.offsetByCodePoints(start, length);
            String candidate = token.substring(start, end);
            if (TERMS.containsKey(candidate))
            {
                return candidate;
            }
        }
        return null;
    }

    public static boolean containsHan(String value)
    {
        if (value == null)
        {
            return false;
        }
        for (int i = 0; i < value.length(); )
        {
            int codePoint = value.codePointAt(i);
            if (isHan(codePoint))
            {
                return true;
            }
            i += Character.charCount(codePoint);
        }
        return false;
    }

    private static boolean isHan(int codePoint)
    {
        return (codePoint >= 0x4E00 && codePoint <= 0x9FFF)
                || (codePoint >= 0x3400 && codePoint <= 0x4DBF)
                || (codePoint >= 0xF900 && codePoint <= 0xFAFF);
    }
}
