package com.haohao.task;

import com.haohao.common.CacheConstants;
import com.haohao.mapper.ForumPostMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 定时将帖子点赞/收藏增量刷回数据库
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostInteractionFlushTask {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ForumPostMapper postMapper;

    /**
     * 每 INTERACTION_FLUSH_CRON_MINUTES 分钟执行一次
     */
    @Scheduled(fixedDelayString = "#{T(java.util.concurrent.TimeUnit).MINUTES.toMillis("
            + CacheConstants.INTERACTION_FLUSH_CRON_MINUTES + ")}")
    public void flushDeltas() {
        flushByPrefix(CacheConstants.POST_LIKE_DELTA_KEY, true);
        flushByPrefix(CacheConstants.POST_COLLECT_DELTA_KEY, false);
    }

    private void flushByPrefix(String prefix, boolean isLike) {
        String pattern = prefix + "*";
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys == null || keys.isEmpty()) {
            return;
        }
        for (String key : keys) {
            try {
                if (key == null) {
                    continue;
                }
                Object val = redisTemplate.opsForValue().get(key);
                if (!(val instanceof Number)) {
                    redisTemplate.delete(key);
                    continue;
                }
                int delta = ((Number) val).intValue();
                if (delta == 0) {
                    redisTemplate.delete(key);
                    continue;
                }
                Long postId = parsePostId(prefix, key);
                if (postId == null) {
                    redisTemplate.delete(key);
                    continue;
                }
                if (isLike) {
                    postMapper.updateLikeCount(postId, delta);
                } else {
                    postMapper.updateCollectCount(postId, delta);
                }
                redisTemplate.delete(key);
                log.info("刷盘帖子计数成功, postId: {}, type: {}, delta: {}", postId, isLike ? "like" : "collect", delta);
            } catch (Exception e) {
                log.warn("刷盘帖子计数失败, key: {}, isLike: {}", key, isLike, e);
            }
        }
    }

    private Long parsePostId(String prefix, String key) {
        if (key == null || !key.startsWith(prefix)) {
            return null;
        }
        try {
            return Long.valueOf(key.substring(prefix.length()));
        } catch (Exception e) {
            return null;
        }
    }
}

