package com.haohao;

import com.haohao.common.CacheConstants;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 社区论坛管理系统启动类
 *
 * @author haohao
 */
@Slf4j
@SpringBootApplication
@EnableScheduling
@MapperScan("com.haohao.mapper")
public class CommunityForumApplication {

    public static void main(String[] args) {
        log.info("启动中...");
        SpringApplication.run(CommunityForumApplication.class, args);
        log.info("启动成功！");
    }

    /**
     * 简单的缓存工具，处理随机过期、空值占位等通用逻辑
     */
    @SuppressWarnings("DataFlowIssue")
    public static final class CacheHelper {

        private CacheHelper() {}

        /**
         * 设置带随机抖动的 TTL，防雪崩
         */
        public static Duration withJitter(Duration base, int jitterSeconds) {
            int jitter = ThreadLocalRandom.current().nextInt(Math.max(1, jitterSeconds));
            return base.plusSeconds(jitter);
        }

        /**
         * 从 Redis 读取对象，如果命中空值占位则返回 null
         */
        @SuppressWarnings("unchecked")
        public static <T> T getValue(RedisTemplate<String, Object> redisTemplate, String key, Class<T> clazz) {
            Object cached = redisTemplate.opsForValue().get(key);
            if (cached == null) {
                return null;
            }
            if (CacheConstants.NULL_VAL.equals(cached)) {
                return null;
            }
            if (clazz.isInstance(cached)) {
                return (T) cached;
            }
            return null;
        }

        /**
         * 写入对象，带随机 TTL
         */
        @SuppressWarnings("DataFlowIssue")
        public static void setValue(RedisTemplate<String, Object> redisTemplate, String key, Object value, Duration ttl, int jitterSeconds) {
            redisTemplate.opsForValue().set(key, value, withJitter(ttl, jitterSeconds));
        }

        /**
         * 写入空值占位，防穿透
         */
        @SuppressWarnings("DataFlowIssue")
        public static void setNull(RedisTemplate<String, Object> redisTemplate, String key, Duration ttl, int jitterSeconds) {
            redisTemplate.opsForValue().set(key, CacheConstants.NULL_VAL, withJitter(ttl, jitterSeconds));
        }
    }
}
