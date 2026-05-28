package com.haohao.mapper;

import com.haohao.entity.po.ForumLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 点赞Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface ForumLikeMapper {

    /**
     * 查询是否已点赞
     */
    ForumLike selectByUserAndTarget(@Param("userId") Long userId, 
                                    @Param("targetId") Long targetId, 
                                    @Param("targetType") Integer targetType);

    /**
     * 插入点赞记录
     */
    int insert(ForumLike like);

    /**
     * 删除点赞记录
     */
    int deleteByUserAndTarget(@Param("userId") Long userId, 
                              @Param("targetId") Long targetId, 
                              @Param("targetType") Integer targetType);

    /**
     * 查询用户对多个目标的点赞状态
     */
    int countByUserAndTarget(@Param("userId") Long userId, 
                             @Param("targetId") Long targetId, 
                             @Param("targetType") Integer targetType);
}
