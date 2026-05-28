package com.haohao.mapper;

import com.haohao.entity.po.ForumCollect;
import com.haohao.entity.vo.PostListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收藏Mapper接口
 *
 * @author haohao
 */
@Mapper
public interface ForumCollectMapper {

    /**
     * 查询是否已收藏
     */
    ForumCollect selectByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);

    /**
     * 插入收藏记录
     */
    int insert(ForumCollect collect);

    /**
     * 删除收藏记录
     */
    int deleteByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);

    /**
     * 查询用户的收藏列表
     */
    List<PostListVO> selectByUserId(@Param("userId") Long userId);

    /**
     * 查询用户是否收藏了某帖子
     */
    int countByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);
}
