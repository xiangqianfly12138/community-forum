package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 板块统计VO
 *
 * @author haohao
 */
@Data
public class SectionStatisticsVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 板块ID */
    private Long sectionId;

    /** 板块名称 */
    private String sectionName;

    /** 帖子数量 */
    private Long postCount;

    /** 今日新增帖子数 */
    private Long todayNewPosts;

    /** 本周新增帖子数 */
    private Long weekNewPosts;

    /** 总浏览量 */
    private Long totalViews;

    /** 总评论数 */
    private Long totalComments;

    /** 总点赞数 */
    private Long totalLikes;
}
