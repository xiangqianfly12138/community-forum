package com.haohao.common;

import java.time.Duration;

/**
 * 缓存相关常量
 */
public final class CacheConstants {

    private CacheConstants() {}

    /** 空值占位，防止穿透 */
    public static final String NULL_VAL = "NULL";

    /** 帖子详情缓存 key 前缀 */
    public static final String POST_DETAIL_KEY = "post:detail:";

    /** 帖子列表缓存 key 前缀（含热门/榜单等分页列表） */
    public static final String POST_LIST_KEY = "post:list:";

    /** 通知未读数缓存 key 前缀 */
    public static final String NOTIFY_UNREAD_KEY = "notify:unread:";

    /** 通知列表缓存 key 前缀 */
    public static final String NOTIFY_LIST_KEY = "notify:list:";

    /** 私信未读统计缓存 key 前缀 */
    public static final String PM_UNREAD_KEY = "pm:unread:";

    /** 用户菜单缓存 key 前缀 */
    public static final String USER_MENU_KEY = "user:menu:";

    /** 用户权限缓存 key 前缀 */
    public static final String USER_PERM_KEY = "user:perm:";

    /** 板块列表/树缓存 key 前缀 */
    public static final String SECTION_LIST_KEY = "section:list:";
    public static final String SECTION_TREE_KEY = "section:tree";

    /* TTL 建议 */
    public static final Duration POST_DETAIL_TTL = Duration.ofSeconds(90);
    public static final Duration POST_LIST_TTL = Duration.ofSeconds(120);
    public static final Duration UNREAD_TTL = Duration.ofSeconds(10);
    public static final Duration USER_MENU_TTL = Duration.ofMinutes(30);
    public static final Duration NOTIFY_LIST_TTL = Duration.ofSeconds(30);

    /** 帖子点赞/收藏增量缓存前缀 */
    public static final String POST_LIKE_DELTA_KEY = "post:like:delta:";
    public static final String POST_COLLECT_DELTA_KEY = "post:collect:delta:";
    /** 增量累积到阈值后写库 */
    public static final int INTERACTION_FLUSH_THRESHOLD = 20;
    /** 增量键的生存时间（防止长时间堆积） */
    public static final Duration INTERACTION_DELTA_TTL = Duration.ofMinutes(10);

    /** 增量定时刷盘频率（分钟） */
    public static final long INTERACTION_FLUSH_CRON_MINUTES = 5L;

    /** 板块缓存 TTL（强一致可用长 TTL，依赖失效） */
    public static final Duration SECTION_TTL = Duration.ofMinutes(60);
}

