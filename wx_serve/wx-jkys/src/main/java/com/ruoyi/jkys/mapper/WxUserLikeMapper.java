package com.ruoyi.jkys.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.jkys.domain.WxUserLike;

/**
 * 用户喜欢/收藏Mapper接口
 */
public interface WxUserLikeMapper
{
    WxUserLike selectWxUserLike(@Param("userNk") String userNk,
                                @Param("itemType") String itemType,
                                @Param("itemId") Long itemId);

    List<WxUserLike> selectWxUserLikeList(@Param("userNk") String userNk,
                                         @Param("itemType") String itemType);

    List<Long> selectWxUserLikeIds(@Param("userNk") String userNk,
                                   @Param("itemType") String itemType);

    int insertWxUserLike(WxUserLike wxUserLike);

    int deleteWxUserLike(@Param("userNk") String userNk,
                         @Param("itemType") String itemType,
                         @Param("itemId") Long itemId);
}
