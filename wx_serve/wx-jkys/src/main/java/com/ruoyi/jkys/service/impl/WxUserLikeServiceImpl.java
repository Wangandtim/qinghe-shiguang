package com.ruoyi.jkys.service.impl;

import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.jkys.domain.WxUserLike;
import com.ruoyi.jkys.mapper.WxUserLikeMapper;
import com.ruoyi.jkys.service.IWxUserLikeService;

/**
 * 用户喜欢/收藏Service业务层处理
 */
@Service
public class WxUserLikeServiceImpl implements IWxUserLikeService
{
    private static final String TYPE_FOOD = "food";
    private static final String TYPE_DISH = "dish";

    @Autowired
    private WxUserLikeMapper wxUserLikeMapper;

    @Override
    public boolean isLiked(String userNk, String itemType, Long itemId)
    {
        if (!valid(userNk, itemType, itemId))
        {
            return false;
        }
        return wxUserLikeMapper.selectWxUserLike(userNk, normalize(itemType), itemId) != null;
    }

    @Override
    public boolean toggleLike(String userNk, String itemType, Long itemId)
    {
        if (!valid(userNk, itemType, itemId))
        {
            return false;
        }
        String type = normalize(itemType);
        WxUserLike existing = wxUserLikeMapper.selectWxUserLike(userNk, type, itemId);
        if (existing != null)
        {
            wxUserLikeMapper.deleteWxUserLike(userNk, type, itemId);
            return false;
        }
        WxUserLike like = new WxUserLike();
        like.setUserNk(userNk);
        like.setItemType(type);
        like.setItemId(itemId);
        like.setCreateTime(DateUtils.getNowDate());
        wxUserLikeMapper.insertWxUserLike(like);
        return true;
    }

    @Override
    public List<WxUserLike> selectUserLikes(String userNk, String itemType)
    {
        if (!valid(userNk, itemType, 1L))
        {
            return Collections.emptyList();
        }
        return wxUserLikeMapper.selectWxUserLikeList(userNk, normalize(itemType));
    }

    @Override
    public List<Long> selectLikedIds(String userNk, String itemType)
    {
        if (!valid(userNk, itemType, 1L))
        {
            return Collections.emptyList();
        }
        return wxUserLikeMapper.selectWxUserLikeIds(userNk, normalize(itemType));
    }

    private boolean valid(String userNk, String itemType, Long itemId)
    {
        if (StringUtils.isEmpty(userNk) || itemId == null)
        {
            return false;
        }
        String type = normalize(itemType);
        return TYPE_FOOD.equals(type) || TYPE_DISH.equals(type);
    }

    private String normalize(String itemType)
    {
        return itemType == null ? "" : itemType.trim().toLowerCase();
    }
}
