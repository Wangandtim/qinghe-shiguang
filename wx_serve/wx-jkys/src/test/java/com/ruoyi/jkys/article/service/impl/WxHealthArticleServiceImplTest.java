package com.ruoyi.jkys.article.service.impl;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import com.ruoyi.jkys.article.client.EuropePmcClient;
import com.ruoyi.jkys.article.client.EuropePmcSearchClient;
import com.ruoyi.jkys.article.domain.ArticleSearchItem;
import com.ruoyi.jkys.article.domain.ArticleSearchResult;
import com.ruoyi.jkys.article.domain.HealthArticleConfig;
import com.ruoyi.jkys.article.domain.WxHealthArticle;
import com.ruoyi.jkys.article.mapper.WxHealthArticleMapper;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class WxHealthArticleServiceImplTest {
    private final WxHealthArticleServiceImpl service = new WxHealthArticleServiceImpl();
    private final List<WxHealthArticle> articles = new ArrayList<>();
    private WxHealthArticle queryArgument;
    private ArticleSearchItem remoteItem;
    private boolean remoteShouldThrow;
    private boolean remoteFromCache;
    private int remoteCalls;
    private int capturedPage;
    private int capturedSize;

    @Before
    public void setup() throws Exception {
        articles.add(article(1L, "控糖,通用"));
        articles.add(article(2L, "高纤,通用"));
        articles.add(article(3L, "蛋白,通用"));
        articles.add(article(4L, "减脂,通用"));
        articles.add(article(5L, "控盐,通用"));
        articles.add(article(6L, "早餐,通用"));
        articles.add(article(7L, "高纤,肠道"));
        articles.add(article(8L, "补水,通用"));
        articles.add(article(9L, "减脂,睡眠"));
        articles.add(article(10L, "酒精,通用"));
        articles.add(article(11L, "咖啡因,通用"));
        articles.add(article(12L, "坚果,通用"));

        WxHealthArticleMapper mapper = (WxHealthArticleMapper) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{WxHealthArticleMapper.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "selectBriefArticles":
                            return articles;
                        case "selectArticleList":
                            queryArgument = (WxHealthArticle) args[0];
                            return articles;
                        case "selectArticleById":
                            return Long.valueOf(1L).equals(args[0]) ? articles.get(0) : null;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });

        remoteItem = new ArticleSearchItem();
        remoteItem.setTitle("Diet and health");
        remoteItem.setAuthors("Zhang A et al.");
        remoteItem.setJournal("Lancet");
        remoteItem.setPmid("123");
        remoteItem.setUrl("https://doi.org/10.1000/xyz");
        remoteItem.setAbstractText("short abstract");
        remoteItem.setSource("Europe PMC");

        EuropePmcSearchClient client = (EuropePmcSearchClient) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{EuropePmcSearchClient.class},
                (proxy, method, args) -> {
                    if ("search".equals(method.getName())) {
                        remoteCalls++;
                        capturedPage = (Integer) args[1];
                        capturedSize = (Integer) args[2];
                        if (remoteShouldThrow) {
                            throw new RuntimeException("boom");
                        }
                        return new EuropePmcClient.SearchPage(Collections.singletonList(remoteItem), remoteFromCache);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });

        inject("wxHealthArticleMapper", mapper);
        inject("europePmcClient", client);
        inject("briefEnabled", true);
        inject("searchEnabled", true);
    }

    @Test
    public void briefLimitIsClampedToOneThroughFive() {
        LocalDate date = LocalDate.of(2026, 11, 4);
        assertEquals(1, service.buildBrief(0, "n", "", date).size());
        assertEquals(5, service.buildBrief(99, "n", "", date).size());
    }

    @Test
    public void briefIsDeterministicForSameNonceAndRotatesForDifferentNonce() {
        LocalDate date = LocalDate.of(2026, 11, 4);
        List<Long> first = ids(service.buildBrief(5, "same", "", date));
        List<Long> second = ids(service.buildBrief(5, "same", "", date));
        List<Long> other = ids(service.buildBrief(5, "other", "", date));
        assertEquals(first, second);
        assertFalse(first.equals(other));
    }

    @Test
    public void briefPrefersTagThenFallsBackToGeneric() {
        LocalDate date = LocalDate.of(2026, 11, 4);
        List<WxHealthArticle> tagMatched = service.buildBrief(5, "n", "控糖", date);
        assertEquals(1, tagMatched.size());

        List<WxHealthArticle> generic = service.buildBrief(5, "n", "不存在", date);
        assertEquals(5, generic.size());
        for (WxHealthArticle item : generic) {
            assertTrue(item.getTags().contains("通用"));
        }

        List<WxHealthArticle> all = service.buildBrief(5, "n", "", date);
        assertEquals(5, all.size());
    }

    @Test
    public void briefKeepsCoverImageFromMapper() {
        LocalDate date = LocalDate.of(2026, 11, 4);
        List<WxHealthArticle> brief = service.buildBrief(3, "n", "", date);
        assertEquals(3, brief.size());
        for (WxHealthArticle item : brief) {
            assertNotNull(item.getCoverImage());
            assertTrue(item.getCoverImage().startsWith("/static/health/"));
        }
    }

    @Test
    public void mapperSelectsCoverImageForBriefAndDetail() throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/mapper/wxapi/WxHealthArticleMapper.xml")) {
            assertNotNull(input);
            try (Scanner scanner = new Scanner(input, "UTF-8")) {
                scanner.useDelimiter("\\A");
                String xml = scanner.hasNext() ? scanner.next() : "";
                assertTrue(fragment(xml, "selectArticleVo").contains("cover_image"));
                assertTrue(fragment(xml, "selectArticleDetailVo").contains("cover_image"));
            }
        }
    }

    private static String fragment(String xml, String id) {
        int start = xml.indexOf("<sql id=\"" + id + "\">");
        assertTrue("missing sql fragment: " + id, start >= 0);
        int end = xml.indexOf("</sql>", start);
        assertTrue("unterminated sql fragment: " + id, end > start);
        return xml.substring(start, end);
    }

    @Test
    public void briefSwitchOffReturnsEmpty() throws Exception {
        inject("briefEnabled", false);
        assertTrue(service.getBrief(3, "n", "").isEmpty());
    }

    @Test
    public void searchSwitchOffReturnsDegradedWithLocalBrief() throws Exception {
        inject("searchEnabled", false);
        ArticleSearchResult result = service.search("营养", 1, 10);
        assertTrue(result.isDegraded());
        assertEquals("联网检索暂不可用，已展示本地精选", result.getMessage());
        assertNull(result.getFromCache());
        assertEquals(3, result.getItems().size());
        assertEquals(0, remoteCalls);
    }

    @Test
    public void searchFailureReturnsDegradedWithLocalBrief() {
        remoteShouldThrow = true;
        ArticleSearchResult result = service.search("营养", 1, 10);
        assertTrue(result.isDegraded());
        assertEquals(3, result.getItems().size());
        assertNull(result.getFromCache());
        assertEquals(1, remoteCalls);
    }

    @Test
    public void searchSuccessReturnsRemoteItemsAndCacheFlag() {
        remoteFromCache = true;
        ArticleSearchResult result = service.search("营养", 1, 10);
        assertFalse(result.isDegraded());
        assertTrue(result.getFromCache());
        assertEquals(1, result.getItems().size());
        assertEquals("Europe PMC", result.getItems().get(0).getSource());
    }

    @Test
    public void searchClampsPageAndSize() {
        service.search("营养", 0, 999);
        assertEquals(1, capturedPage);
        assertEquals(20, capturedSize);
    }

    @Test
    public void listPassesCategoryAndDetailReturnsNullWhenMissing() {
        WxHealthArticle query = new WxHealthArticle();
        query.setCategory("控糖");
        assertEquals(12, service.selectArticleList(query).size());
        assertSame(query, queryArgument);
        assertNotNull(service.selectArticleById(1L));
        assertNull(service.selectArticleById(99L));
    }

    @Test
    public void configReflectsSwitches() throws Exception {
        inject("briefEnabled", false);
        inject("searchEnabled", false);
        HealthArticleConfig config = service.getConfig();
        assertFalse(config.isBriefEnabled());
        assertFalse(config.isSearchEnabled());
    }

    private static List<Long> ids(List<WxHealthArticle> list) {
        List<Long> result = new ArrayList<>();
        for (WxHealthArticle article : list) {
            result.add(article.getArticleId());
        }
        return result;
    }

    private static WxHealthArticle article(Long id, String tags) {
        WxHealthArticle article = new WxHealthArticle();
        article.setArticleId(id);
        article.setTitle("文章" + id);
        article.setSummary("摘要" + id);
        article.setSourceName("中国营养学会");
        article.setSourceUrl("https://www.cnsoc.org/");
        article.setCoverImage("/static/health/cover-" + id + ".jpg");
        article.setTags(tags);
        return article;
    }

    private void inject(String name, Object value) throws Exception {
        Field field = WxHealthArticleServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, value);
    }
}
