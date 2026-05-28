package com.haohao.service;

import com.haohao.entity.vo.PostListVO;

import java.util.List;

/**
 * 互动服务接口（点赞、收藏）
 *
 * @author haohao
 */
public interface InteractionService {

    /**
     * 点赞帖子
     *
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return true-点赞成功 false-取消点赞
     */
    boolean likePost(Long userId, Long postId);

    /**
     * 点赞评论
     *
     * @param userId    用户ID
     * @param commentId 评论ID
     * @return true-点赞成功 false-取消点赞
     */
    boolean likeComment(Long userId, Long commentId);

    /**
     * 收藏帖子
     *
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return true-收藏成功 false-取消收藏
     */
    boolean collectPost(Long userId, Long postId);

    /**
     * 获取用户收藏列表
     *
     * @param userId 用户ID
     * @return 收藏的帖子列表
     */
    List<PostListVO> getUserCollects(Long userId);

    /**
     * 检查用户是否已点赞帖子
     *
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 是否已点赞
     */
    boolean hasLikedPost(Long userId, Long postId);

    /**
     * 检查用户是否已收藏帖子
     *
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 是否已收藏
     */
    boolean hasCollectedPost(Long userId, Long postId);
}
