package com.haohao.service.impl;

import com.haohao.common.ResultCode;
import com.haohao.common.CacheConstants;
import com.haohao.entity.po.ForumCollect;
import com.haohao.entity.po.ForumComment;
import com.haohao.entity.po.ForumLike;
import com.haohao.entity.po.ForumPost;
import com.haohao.entity.vo.PostListVO;
import com.haohao.exception.BusinessException;
import com.haohao.mapper.ForumCollectMapper;
import com.haohao.mapper.ForumCommentMapper;
import com.haohao.mapper.ForumLikeMapper;
import com.haohao.mapper.ForumPostMapper;
import com.haohao.service.InteractionService;
import com.haohao.service.NotificationService;
import org.springframework.data.redis.core.RedisTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * 互动服务实现类
 *
 * @author haohao
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InteractionServiceImpl implements InteractionService {

    private static final int TARGET_TYPE_POST = 1;
    private static final int TARGET_TYPE_COMMENT = 2;

    private final ForumLikeMapper likeMapper;
    private final ForumCollectMapper collectMapper;
    private final ForumPostMapper postMapper;
    private final ForumCommentMapper commentMapper;
    private final NotificationService notificationService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likePost(Long userId, Long postId) {
        // 校验帖子是否存在
        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 查询是否已点赞
        ForumLike like = likeMapper.selectByUserAndTarget(userId, postId, TARGET_TYPE_POST);

        if (like != null) {
            // 已点赞，取消点赞
            likeMapper.deleteByUserAndTarget(userId, postId, TARGET_TYPE_POST);
            accumulatePostMetric(postId, CacheConstants.POST_LIKE_DELTA_KEY, -1, true);
            log.info("取消点赞帖子, userId: {}, postId: {}", userId, postId);
            clearPostCache(postId);
            return false;
        } else {
            // 未点赞，添加点赞
            like = new ForumLike();
            like.setUserId(userId);
            like.setTargetId(postId);
            like.setTargetType(TARGET_TYPE_POST);
            like.setCreateTime(LocalDateTime.now());
            likeMapper.insert(like);
            accumulatePostMetric(postId, CacheConstants.POST_LIKE_DELTA_KEY, 1, true);
            log.info("点赞帖子成功, userId: {}, postId: {}", userId, postId);
            clearPostCache(postId);
            
            // 发送通知
            notificationService.sendLikeNotification(userId, post.getUserId(), postId, TARGET_TYPE_POST);
            
            return true;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeComment(Long userId, Long commentId) {
        // 校验评论是否存在
        ForumComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 查询是否已点赞
        ForumLike like = likeMapper.selectByUserAndTarget(userId, commentId, TARGET_TYPE_COMMENT);

        if (like != null) {
            // 已点赞，取消点赞
            likeMapper.deleteByUserAndTarget(userId, commentId, TARGET_TYPE_COMMENT);
            commentMapper.updateLikeCount(commentId, -1);
            log.info("取消点赞评论, userId: {}, commentId: {}", userId, commentId);
            return false;
        } else {
            // 未点赞，添加点赞
            like = new ForumLike();
            like.setUserId(userId);
            like.setTargetId(commentId);
            like.setTargetType(TARGET_TYPE_COMMENT);
            like.setCreateTime(LocalDateTime.now());
            likeMapper.insert(like);
            commentMapper.updateLikeCount(commentId, 1);
            log.info("点赞评论成功, userId: {}, commentId: {}", userId, commentId);
            
            // 发送通知
            notificationService.sendLikeNotification(userId, comment.getUserId(), commentId, TARGET_TYPE_COMMENT);
            
            return true;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean collectPost(Long userId, Long postId) {
        // 校验帖子是否存在
        ForumPost post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException(ResultCode.DATA_NOT_EXIST);
        }

        // 查询是否已收藏
        ForumCollect collect = collectMapper.selectByUserAndPost(userId, postId);

        if (collect != null) {
            // 已收藏，取消收藏
            collectMapper.deleteByUserAndPost(userId, postId);
            accumulatePostMetric(postId, CacheConstants.POST_COLLECT_DELTA_KEY, -1, false);
            log.info("取消收藏帖子, userId: {}, postId: {}", userId, postId);
            clearPostCache(postId);
            return false;
        } else {
            // 未收藏，添加收藏
            collect = new ForumCollect();
            collect.setUserId(userId);
            collect.setPostId(postId);
            collect.setCreateTime(LocalDateTime.now());
            collectMapper.insert(collect);
            accumulatePostMetric(postId, CacheConstants.POST_COLLECT_DELTA_KEY, 1, false);
            log.info("收藏帖子成功, userId: {}, postId: {}", userId, postId);
            clearPostCache(postId);
            
            // 发送通知
            notificationService.sendCollectNotification(userId, post.getUserId(), postId);
            
            return true;
        }
    }

    @Override
    public List<PostListVO> getUserCollects(Long userId) {
        return collectMapper.selectByUserId(userId);
    }

    @Override
    public boolean hasLikedPost(Long userId, Long postId) {
        return likeMapper.countByUserAndTarget(userId, postId, TARGET_TYPE_POST) > 0;
    }

    @Override
    public boolean hasCollectedPost(Long userId, Long postId) {
        return collectMapper.countByUserAndPost(userId, postId) > 0;
    }

    private void clearPostCache(Long postId) {
        if (postId == null) {
            return;
        }
        String detailKey = com.haohao.common.CacheConstants.POST_DETAIL_KEY + postId;
        redisTemplate.delete(detailKey);
    }

    /**
     * 累积点赞/收藏增量，达到阈值写库并重置
     * @param postId 帖子ID
     * @param keyPrefix 前缀
     * @param delta 本次增量（可为负）
     * @param isLike 是否点赞（true 点赞，false 收藏）
     */
    private void accumulatePostMetric(Long postId, String keyPrefix, int delta, boolean isLike) {
        if (postId == null) {
            return;
        }
        String key = keyPrefix + postId;
        Long current = redisTemplate.opsForValue().increment(key, delta);
        if (current == null) {
            current = 0L;
        }
        redisTemplate.expire(key, Objects.requireNonNull(CacheConstants.INTERACTION_DELTA_TTL));

        if (Math.abs(current) >= CacheConstants.INTERACTION_FLUSH_THRESHOLD) {
            try {
                if (isLike) {
                    postMapper.updateLikeCount(postId, current.intValue());
                } else {
                    postMapper.updateCollectCount(postId, current.intValue());
                }
            } finally {
                redisTemplate.delete(key);
                clearPostCache(postId);
            }
        }
    }
}
