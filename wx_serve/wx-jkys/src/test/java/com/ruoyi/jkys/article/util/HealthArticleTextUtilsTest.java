package com.ruoyi.jkys.article.util;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class HealthArticleTextUtilsTest {
    @Test
    public void queryValidationRemovesControlCharactersAndChecksLength() {
        assertEquals("营养 健康", HealthArticleTextUtils.normalizeQuery(" 营养\n健康 "));
        assertNull(HealthArticleTextUtils.normalizeQuery("a"));
        assertNull(HealthArticleTextUtils.normalizeQuery(repeat("a", 61)));
        assertNull(HealthArticleTextUtils.normalizeQuery(" \n\t "));
    }

    @Test
    public void abstractTruncationNeverExceedsLimit() {
        String text = repeat("营", 600);
        String result = HealthArticleTextUtils.truncate(text, 500);
        assertEquals(500, result.codePointCount(0, result.length()));
        assertEquals("…", result.substring(result.length() - 1));
    }

    @Test
    public void htmlAndEntitiesAreCleaned() {
        assertEquals("维生素 C 与 膳食纤维", HealthArticleTextUtils.cleanText("<p>维生素&nbsp;C</p> 与 <b>膳食纤维</b>"));
    }

    @Test
    public void authorsKeepFirstThreeAndAddEtAl() {
        assertEquals("Zhang A, Li B, Wang C et al.",
                HealthArticleTextUtils.formatAuthors("Zhang A, Li B, Wang C, Zhao D"));
        assertEquals("Zhang A, Li B", HealthArticleTextUtils.formatAuthors("Zhang A, Li B"));
    }

    @Test
    public void urlPrefersDoiThenEuropePmc() {
        assertEquals("https://doi.org/10.1000/xyz",
                HealthArticleTextUtils.buildSourceUrl("10.1000/xyz", "MED", "123"));
        assertEquals("https://europepmc.org/article/MED/123",
                HealthArticleTextUtils.buildSourceUrl("", "MED", "123"));
        assertEquals("", HealthArticleTextUtils.buildSourceUrl("", "", ""));
    }

    @Test
    public void deterministicSeedIsStable() {
        assertEquals(HealthArticleTextUtils.deterministicSeed("2026-11-04|abc|通用"),
                HealthArticleTextUtils.deterministicSeed("2026-11-04|abc|通用"));
    }

    private static String repeat(String value, int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builder.append(value);
        }
        return builder.toString();
    }
}
