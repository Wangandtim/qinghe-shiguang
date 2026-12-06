package com.ruoyi.jkys.article.controller;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.jkys.article.domain.ArticleSearchItem;
import com.ruoyi.jkys.article.domain.ArticleSearchResult;
import com.ruoyi.jkys.article.domain.HealthArticleConfig;
import com.ruoyi.jkys.article.domain.WxHealthArticle;
import com.ruoyi.jkys.article.service.IWxHealthArticleService;
import org.junit.Before;
import org.junit.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class WxHealthArticleControllerTest {
    private final WxHealthArticleController controller = new WxHealthArticleController();
    private final WxHealthArticle article = article();
    private final ArticleSearchResult searchResult = searchResult();

    @Before
    public void setup() throws Exception {
        IWxHealthArticleService service = (IWxHealthArticleService) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{IWxHealthArticleService.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getConfig":
                            return new HealthArticleConfig(true, true);
                        case "selectArticleList":
                            return Collections.singletonList(article);
                        case "selectArticleById":
                            return Long.valueOf(1L).equals(args[0]) ? article : null;
                        case "getBrief":
                            return Collections.singletonList(article);
                        case "search":
                            return searchResult;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
        Field field = WxHealthArticleController.class.getDeclaredField("wxHealthArticleService");
        field.setAccessible(true);
        field.set(controller, service);
    }

    @Test
    public void routesAreExposedUnderArticleApi() throws Exception {
        assertEquals("/wxapi/article", WxHealthArticleController.class.getAnnotation(RequestMapping.class).value()[0]);
        assertEquals("/config", mapping("config"));
        assertEquals("/list", mapping("list"));
        assertEquals("/brief", mapping("brief"));
        assertEquals("/search", mapping("search"));
        assertEquals("/{articleId}", mapping("getInfo"));
    }

    @Test
    public void configReturnsBothSwitches() {
        AjaxResult result = controller.config();
        assertEquals(200, result.get("code"));
        HealthArticleConfig config = (HealthArticleConfig) result.get("data");
        assertTrue(config.isBriefEnabled());
        assertTrue(config.isSearchEnabled());
    }

    @Test
    public void briefReturnsArticleArray() {
        AjaxResult result = controller.brief(3, "", "");
        assertEquals(200, result.get("code"));
        assertEquals(1, ((List<?>) result.get("data")).size());
    }

    @Test
    public void invalidQueryReturnsBadRequest() {
        AjaxResult result = controller.search("a", 1, 10);
        assertEquals(400, result.get("code"));
        assertNull(result.get("data"));
    }

    @Test
    public void searchReturnsDegradedStructure() {
        AjaxResult result = controller.search("营养", 1, 10);
        assertEquals(200, result.get("code"));
        ArticleSearchResult data = (ArticleSearchResult) result.get("data");
        assertFalse(data.isDegraded());
        assertEquals(1, data.getItems().size());
    }

    @Test
    public void detailReturnsNullWhenMissing() {
        AjaxResult result = controller.getInfo(99L);
        assertEquals(200, result.get("code"));
        assertNull(result.get("data"));
    }

    private static String mapping(String methodName) throws Exception {
        return WxHealthArticleController.class.getMethod(methodName, parameterTypes(methodName))
                .getAnnotation(GetMapping.class).value()[0];
    }

    private static Class<?>[] parameterTypes(String methodName) {
        if ("config".equals(methodName)) {
            return new Class<?>[0];
        }
        if ("brief".equals(methodName)) {
            return new Class<?>[]{Integer.class, String.class, String.class};
        }
        if ("search".equals(methodName)) {
            return new Class<?>[]{String.class, Integer.class, Integer.class};
        }
        if ("getInfo".equals(methodName)) {
            return new Class<?>[]{Long.class};
        }
        return new Class<?>[]{WxHealthArticle.class};
    }

    private static WxHealthArticle article() {
        WxHealthArticle item = new WxHealthArticle();
        item.setArticleId(1L);
        item.setTitle("文章");
        item.setSummary("摘要");
        return item;
    }

    private static ArticleSearchResult searchResult() {
        ArticleSearchItem item = new ArticleSearchItem();
        item.setTitle("Diet and health");
        item.setSource("Europe PMC");
        ArticleSearchResult result = new ArticleSearchResult();
        result.setDegraded(false);
        result.setFromCache(false);
        result.setItems(Arrays.asList(item));
        return result;
    }
}
