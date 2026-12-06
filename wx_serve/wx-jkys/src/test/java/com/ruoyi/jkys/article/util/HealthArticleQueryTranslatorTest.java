package com.ruoyi.jkys.article.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class HealthArticleQueryTranslatorTest
{
    @Test
    public void expandsSingleChineseTermWithEnglishSynonyms()
    {
        String expanded = HealthArticleQueryTranslator.expand("膳食纤维");
        assertTrue(expanded.contains("\"膳食纤维\""));
        assertTrue(expanded.contains("\"dietary fiber\""));
        assertTrue(expanded.contains("OR"));
    }

    @Test
    public void joinsMultipleChineseTermsWithAnd()
    {
        String expanded = HealthArticleQueryTranslator.expand("膳食纤维 血糖");
        assertTrue(expanded.contains("\"dietary fiber\""));
        assertTrue(expanded.contains("\"blood glucose\""));
        assertTrue(expanded.contains(" AND "));
    }

    @Test
    public void expandsCompoundTermWithoutSpaces()
    {
        String expanded = HealthArticleQueryTranslator.expand("膳食纤维血糖");
        assertTrue(expanded.contains("\"dietary fiber\""));
        assertTrue(expanded.contains("\"blood glucose\""));
    }

    @Test
    public void keepsEnglishQueryAsGroupedExpression()
    {
        assertEquals("(vitamin D)", HealthArticleQueryTranslator.expand("vitamin D"));
        assertFalse(HealthArticleQueryTranslator.expand("vitamin D").contains("OR"));
    }

    @Test
    public void handlesVitaminDTokenWithLatinSuffix()
    {
        String expanded = HealthArticleQueryTranslator.expand("维生素D");
        assertTrue(expanded.contains("\"vitamin D\""));
    }

    @Test
    public void escapesEmbeddedQuotes()
    {
        String expanded = HealthArticleQueryTranslator.expand("\"膳食纤维\"");
        assertFalse(expanded.contains("\"\""));
        assertTrue(expanded.contains("dietary fiber"));
    }
}
