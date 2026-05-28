package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 帖子统计VO
 *
 * @author haohao
 */
@Data
public class PostStatisticsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 总帖子数 */
    private Long totalPosts;

    /** 今日新增帖子数 */
    private Long todayNewPosts;

    /** 本周新增帖子数 */
    private Long weekNewPosts;

    /** 本月新增帖子数 */
    private Long monthNewPosts;

    /** 待审核帖子数 */
    private Long pendingPosts;

    /** 精华帖数 */
    private Long essencePosts;

    /** 置顶帖数 */
    private Long topPosts;

    /** 总浏览量 */
    private Long totalViews;

    /** 总评论数 */
    private Long totalComments;

    /** 总点赞数 */
    private Long totalLikes;
}
