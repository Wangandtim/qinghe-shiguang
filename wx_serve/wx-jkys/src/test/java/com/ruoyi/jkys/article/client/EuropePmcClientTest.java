package com.ruoyi.jkys.article.client;

import java.util.List;
import com.ruoyi.jkys.article.domain.ArticleSearchItem;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class EuropePmcClientTest {
    private static final String JSON = "{\"resultList\":{\"result\":["
            + "{\"id\":\"123\",\"source\":\"MED\",\"pmid\":\"123\",\"title\":\"Diet and health\","
            + "\"authorString\":\"Zhang A, Li B, Wang C, Zhao D\",\"journalTitle\":\"Lancet\","
            + "\"pubYear\":\"2024\",\"doi\":\"10.1000/xyz\","
            + "\"abstractText\":\"<p>" + repeat("营", 600) + "</p>\"}"
            + "]}}";

    @Test
    public void parsesMetadataAndTruncatesAbstract() throws Exception {
        FakeClient client = new FakeClient(JSON);
        EuropePmcClient.SearchPage page = client.search("nutrition", 1, 10);
        assertEquals(1, page.getItems().size());
        assertFalse(page.isFromCache());
        ArticleSearchItem item = page.getItems().get(0);
        assertEquals("Diet and health", item.getTitle());
        assertEquals("Zhang A, Li B, Wang C et al.", item.getAuthors());
        assertEquals("Lancet", item.getJournal());
        assertEquals("2024", item.getPubYear());
        assertEquals("10.1000/xyz", item.getDoi());
        assertEquals("123", item.getPmid());
        assertEquals("https://doi.org/10.1000/xyz", item.getUrl());
        assertEquals("Europe PMC", item.getSource());
        assertEquals(500, item.getAbstractText().codePointCount(0, item.getAbstractText().length()));
    }

    @Test
    public void buildUrlEncodesQueryAndFilters() {
        String url = new EuropePmcClient().buildUrl("nutrition", 1, 10);
        assertTrue(url.contains("SRC"));
        assertTrue(url.contains("resultType=core"));
        assertTrue(url.contains("HAS_ABSTRACT"));
        assertFalse(url.contains("sort="));
    }

    @Test
    public void buildUrlExpandsChineseNutritionTerms() {
        String url = new EuropePmcClient().buildUrl("膳食纤维 血糖", 1, 10);
        assertTrue(url.contains("dietary"));
        assertTrue(url.contains("glucose"));
        assertTrue(url.contains("SRC"));
    }

    @Test
    public void secondSearchHitsMemoryCache() throws Exception {
        FakeClient client = new FakeClient(JSON);
        EuropePmcClient.SearchPage first = client.search("nutrition", 1, 10);
        EuropePmcClient.SearchPage second = client.search("nutrition", 1, 10);
        assertFalse(first.isFromCache());
        assertTrue(second.isFromCache());
        assertEquals(1, client.calls);
        assertEquals("123", second.getItems().get(0).getPmid());
    }

    @Test
    public void usesEuropePmcUrlWhenDoiMissing() throws Exception {
        FakeClient client = new FakeClient("{\"resultList\":{\"result\":[{"
                + "\"id\":\"456\",\"source\":\"MED\",\"pmid\":\"456\",\"title\":\"Nutrition review\","
                + "\"authorString\":\"Li A\",\"journalTitle\":\"BMJ\",\"pubYear\":\"2023\","
                + "\"abstractText\":\"A short abstract.\"}]}}");
        EuropePmcClient.SearchPage page = client.search("diet", 1, 10);
        assertEquals("https://europepmc.org/article/MED/456", page.getItems().get(0).getUrl());
    }

    @Test
    public void slicesRequestedPageFromWiderResponse() throws Exception {
        FakeClient client = new FakeClient("{\"resultList\":{\"result\":["
                + "{\"id\":\"1\",\"source\":\"MED\",\"title\":\"One\",\"abstractText\":\"A\"},"
                + "{\"id\":\"2\",\"source\":\"MED\",\"title\":\"Two\",\"abstractText\":\"B\"}"
                + "]}}");
        EuropePmcClient.SearchPage second = client.search("diet", 2, 1);
        List<ArticleSearchItem> items = second.getItems();
        assertEquals(1, items.size());
        assertEquals("Two", items.get(0).getTitle());
        assertFalse(second.isHasMore());

        EuropePmcClient.SearchPage first = client.search("diet", 1, 1);
        assertEquals("One", first.getItems().get(0).getTitle());
        assertTrue(first.isHasMore());
    }

    private static String repeat(String value, int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builder.append(value);
        }
        return builder.toString();
    }

    private static class FakeClient extends EuropePmcClient {
        private final String body;
        private int calls;

        private FakeClient(String body) {
            this.body = body;
        }

        @Override
        protected String fetch(String url) {
            calls++;
            return body;
        }
    }
}
