package com.ruoyi.jkys.article.client;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.jkys.article.domain.ArticleSearchItem;
import com.ruoyi.jkys.article.util.HealthArticleQueryTranslator;
import com.ruoyi.jkys.article.util.HealthArticleTextUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Europe PMC 检索适配器，只读取题录与摘要，不请求全文。
 */
@Component
public class EuropePmcClient implements EuropePmcSearchClient
{
    private static final Logger logger = LoggerFactory.getLogger(EuropePmcClient.class);

    private static final String SEARCH_URL = "https://www.ebi.ac.uk/europepmc/webservices/rest/search";
    private static final String USER_AGENT = "QingheHealthArticle/1.0";
    private static final long CACHE_TTL_MS = 3600_000L;
    private static final int CACHE_MAX = 200;
    private static final int MAX_CONCURRENT = 4;
    private static final int ABSTRACT_LIMIT = 500;

    @Value("${health.article.search.proxy:}")
    private String proxy = "";

    @Value("${health.article.search.timeout-ms:4000}")
    private int timeoutMs = 4000;

    private final Semaphore semaphore = new Semaphore(MAX_CONCURRENT);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final LinkedHashMap<String, CacheEntry> cache = new LinkedHashMap<String, CacheEntry>(16, 0.75f, true)
    {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest)
        {
            return size() > CACHE_MAX;
        }
    };

    public SearchPage search(String query, int page, int size) throws Exception
    {
        int safePage = clamp(page, 1, 20);
        int safeSize = clamp(size, 1, 20);
        String key = sha1(query + "|" + safePage + "|" + safeSize);

        synchronized (cache)
        {
            CacheEntry entry = cache.get(key);
            if (entry != null)
            {
                if (!entry.isExpired())
                {
                    return new SearchPage(new ArrayList<>(entry.items), true, entry.hasMore);
                }
                cache.remove(key);
            }
        }

        boolean acquired;
        try
        {
            acquired = semaphore.tryAcquire(5, TimeUnit.SECONDS);
        }
        catch (InterruptedException ex)
        {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("search interrupted");
        }
        if (!acquired)
        {
            throw new IllegalStateException("search concurrency limit");
        }

        long start = System.currentTimeMillis();
        try
        {
            String url = buildUrl(query, safePage, safeSize);
            String body = fetch(url);
            List<ArticleSearchItem> all = parse(body);
            int from = Math.min((safePage - 1) * safeSize, all.size());
            int to = Math.min(from + safeSize, all.size());
            List<ArticleSearchItem> items = new ArrayList<>(all.subList(from, to));
            boolean hasMore = to < all.size();
            synchronized (cache)
            {
                cache.put(key, new CacheEntry(items, System.currentTimeMillis(), hasMore));
            }
            logger.info("europepmc search qlen={} page={} size={} cost={}ms items={} hasMore={}",
                    query.length(), safePage, safeSize, System.currentTimeMillis() - start, items.size(), hasMore);
            return new SearchPage(items, false, hasMore);
        }
        finally
        {
            semaphore.release();
        }
    }

    /**
     * 提取为 protected 方法，便于单元测试注入固定 JSON 而不访问外网。
     */
    protected String fetch(String url) throws Exception
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);
        applyProxy(factory);

        RestTemplate restTemplate = new RestTemplate(factory);
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.USER_AGENT, USER_AGENT);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        HttpEntity<String> entity = new HttpEntity<String>(headers);
        // 传入已编码的 URI，避免 RestTemplate 把 %20/%22 当成模板再次编码。
        ResponseEntity<String> response = restTemplate.exchange(URI.create(url), HttpMethod.GET, entity, String.class);
        return response.getBody();
    }

    protected String buildUrl(String query, int page, int size)
    {
        String expanded = HealthArticleQueryTranslator.expand(query);
        String effectiveQuery = "(" + expanded + ") AND SRC:MED AND PUB_TYPE:\"Journal Article\" AND HAS_ABSTRACT:Y";
        // 多取 1 条用于判断 hasMore；切片仍按 page*size 进行。
        int requestSize = Math.min(page * size + 1, 1000);
        return UriComponentsBuilder.fromHttpUrl(SEARCH_URL)
                .queryParam("query", effectiveQuery)
                .queryParam("format", "json")
                .queryParam("pageSize", requestSize)
                .queryParam("resultType", "core")
                .build()
                .encode()
                .toUriString();
    }

    protected List<ArticleSearchItem> parse(String body) throws Exception
    {
        JsonNode root = objectMapper.readTree(body);
        JsonNode results = root.path("resultList").path("result");
        List<ArticleSearchItem> items = new ArrayList<>();
        if (!results.isArray())
        {
            return items;
        }
        for (JsonNode node : results)
        {
            String title = HealthArticleTextUtils.cleanText(node.path("title").asText(""));
            String abstractText = HealthArticleTextUtils.truncate(
                    HealthArticleTextUtils.cleanText(node.path("abstractText").asText("")), ABSTRACT_LIMIT);
            if (title.isEmpty() || abstractText.isEmpty())
            {
                continue;
            }
            String source = node.path("source").asText("");
            String id = node.path("id").asText("");
            String pmid = node.path("pmid").asText("");
            if (pmid.isEmpty() && "MED".equals(source))
            {
                pmid = id;
            }
            String journal = node.path("journalTitle").asText("");
            if (journal.isEmpty())
            {
                journal = node.path("journalInfo").path("journal").path("title").asText("");
            }
            String doi = node.path("doi").asText("");

            ArticleSearchItem item = new ArticleSearchItem();
            item.setTitle(HealthArticleTextUtils.truncate(title, 200));
            item.setAuthors(HealthArticleTextUtils.formatAuthors(node.path("authorString").asText("")));
            item.setJournal(HealthArticleTextUtils.truncate(HealthArticleTextUtils.cleanText(journal), 255));
            item.setPubYear(node.path("pubYear").asText(""));
            item.setDoi(doi);
            item.setPmid(pmid);
            item.setUrl(HealthArticleTextUtils.buildSourceUrl(doi, source, id));
            item.setAbstractText(abstractText);
            item.setSource("Europe PMC");
            items.add(item);
        }
        return items;
    }

    private void applyProxy(SimpleClientHttpRequestFactory factory)
    {
        if (proxy == null || proxy.trim().isEmpty())
        {
            return;
        }
        try
        {
            URI uri = URI.create(proxy.trim());
            String host = uri.getHost();
            if (host != null)
            {
                int port = uri.getPort() > 0 ? uri.getPort() : 80;
                factory.setProxy(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(host, port)));
            }
        }
        catch (Exception ex)
        {
            logger.warn("invalid health article search proxy, fallback to direct connection");
        }
    }

    private String sha1(String value)
    {
        try
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : bytes)
            {
                builder.append(String.format("%02x", b & 0xff));
            }
            return builder.toString();
        }
        catch (Exception ex)
        {
            return Integer.toHexString(value.hashCode());
        }
    }

    private static int clamp(int value, int min, int max)
    {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * 测试用：清空内存缓存。
     */
    void clearCache()
    {
        synchronized (cache)
        {
            cache.clear();
        }
    }

    public static class SearchPage
    {
        private final List<ArticleSearchItem> items;
        private final boolean fromCache;
        private final boolean hasMore;

        public SearchPage(List<ArticleSearchItem> items, boolean fromCache)
        {
            this(items, fromCache, false);
        }

        public SearchPage(List<ArticleSearchItem> items, boolean fromCache, boolean hasMore)
        {
            this.items = items;
            this.fromCache = fromCache;
            this.hasMore = hasMore;
        }

        public List<ArticleSearchItem> getItems()
        {
            return items;
        }

        public boolean isFromCache()
        {
            return fromCache;
        }

        public boolean isHasMore()
        {
            return hasMore;
        }
    }

    private static class CacheEntry
    {
        private final List<ArticleSearchItem> items;
        private final long createdAt;
        private final boolean hasMore;

        private CacheEntry(List<ArticleSearchItem> items, long createdAt, boolean hasMore)
        {
            this.items = items;
            this.createdAt = createdAt;
            this.hasMore = hasMore;
        }

        private boolean isExpired()
        {
            return System.currentTimeMillis() - createdAt > CACHE_TTL_MS;
        }
    }
}
