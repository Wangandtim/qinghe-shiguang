package com.ruoyi.jkys.service.impl;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.Before;
import org.junit.Test;
import com.ruoyi.jkys.domain.WxUserLike;
import com.ruoyi.jkys.mapper.WxUserLikeMapper;
import static org.junit.Assert.*;

public class WxUserLikeServiceImplTest {
    private final WxUserLikeServiceImpl service = new WxUserLikeServiceImpl();
    private final Map<String, WxUserLike> store = new ConcurrentHashMap<>();

    @Before
    public void setup() throws Exception {
        inject("wxUserLikeMapper", Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{WxUserLikeMapper.class}, (proxy, method, args) -> {
                    if ("selectWxUserLike".equals(method.getName())) {
                        return store.get(key((String) args[0], (String) args[1], (Long) args[2]));
                    }
                    if ("insertWxUserLike".equals(method.getName())) {
                        WxUserLike like = (WxUserLike) args[0];
                        like.setCreateTime(like.getCreateTime() == null ? new Date() : like.getCreateTime());
                        store.put(key(like.getUserNk(), like.getItemType(), like.getItemId()), like);
                        return 1;
                    }
                    if ("deleteWxUserLike".equals(method.getName())) {
                        store.remove(key((String) args[0], (String) args[1], (Long) args[2]));
                        return 1;
                    }
                    if ("selectWxUserLikeList".equals(method.getName())) {
                        return filter((String) args[0], (String) args[1]);
                    }
                    if ("selectWxUserLikeIds".equals(method.getName())) {
                        List<Long> ids = new ArrayList<>();
                        filter((String) args[0], (String) args[1]).forEach(item -> ids.add(item.getItemId()));
                        return ids;
                    }
                    throw new UnsupportedOperationException(method.getName());
                }));
    }

    @Test
    public void toggleLikesThenUnlikes() {
        assertFalse(service.isLiked("user", "dish", 1L));
        assertTrue(service.toggleLike("user", "dish", 1L));
        assertTrue(service.isLiked("user", "dish", 1L));
        assertFalse(service.toggleLike("user", "dish", 1L));
        assertFalse(service.isLiked("user", "dish", 1L));
    }

    @Test
    public void likesAreScopedByUserAndItem() {
        assertTrue(service.toggleLike("user-a", "dish", 1L));
        assertTrue(service.toggleLike("user-b", "dish", 1L));
        assertTrue(service.toggleLike("user-a", "food", 1L));
        assertEquals(1, service.selectLikedIds("user-a", "dish").size());
        assertEquals(1, service.selectLikedIds("user-b", "dish").size());
        assertEquals(1, service.selectLikedIds("user-a", "food").size());
        assertFalse(service.isLiked("user-a", "dish", 2L));
    }

    @Test
    public void invalidTypeOrUserIsRejected() {
        assertFalse(service.toggleLike("", "dish", 1L));
        assertFalse(service.toggleLike("user", "unknown", 1L));
        assertFalse(service.toggleLike("user", "dish", null));
        assertTrue(service.selectUserLikes("user", "unknown").isEmpty());
        assertTrue(service.selectLikedIds("", "dish").isEmpty());
    }

    private List<WxUserLike> filter(String userNk, String type) {
        List<WxUserLike> result = new ArrayList<>();
        for (WxUserLike like : store.values()) {
            if (like.getUserNk().equals(userNk) && like.getItemType().equals(type)) {
                result.add(like);
            }
        }
        return result;
    }

    private String key(String userNk, String type, Long id) {
        return userNk + "|" + type + "|" + id;
    }

    private void inject(String name, Object dependency) throws Exception {
        Field field = WxUserLikeServiceImpl.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(service, dependency);
    }
}
