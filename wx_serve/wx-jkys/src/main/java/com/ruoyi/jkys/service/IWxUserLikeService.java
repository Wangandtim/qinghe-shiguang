package com.ruoyi.jkys.service;

import java.util.List;
import com.ruoyi.jkys.domain.WxUserLike;

/**
 * 用户喜欢/收藏Service接口
 */
public interface IWxUserLikeService
{
    boolean isLiked(String userNk, String itemType, Long itemId);

    boolean toggleLike(String userNk, String itemType, Long itemId);

    List<WxUserLike> selectUserLikes(String userNk, String itemType);

    List<Long> selectLikedIds(String userNk, String itemType);
}
