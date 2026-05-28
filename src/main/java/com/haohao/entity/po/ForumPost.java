package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子实体类
 *
 * @author haohao
 */
@Data
public class ForumPost implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 帖子ID */
    private Long id;

    /** 板块ID */
    private Long sectionId;

    /** 作者ID */
    private Long userId;

    /** 帖子标题 */
    private String title;

    /** 帖子内容 */
    private String content;

    /** 内容摘要 */
    private String summary;

    /** 封面图片 */
    private String coverImage;

    /** 浏览量 */
    private Integer viewCount;

    /** 点赞数 */
    private Integer likeCount;

    /** 评论数 */
    private Integer commentCount;

    /** 收藏数 */
    private Integer collectCount;

    /** 是否置顶：0-否 1-是 */
    private Integer isTop;

    /** 是否精华：0-否 1-是 */
    private Integer isEssence;

    /** 审核状态：0-待审核 1-审核通过 2-审核不通过 */
    private Integer auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 状态：0-草稿 1-已发布 2-已下架 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 是否删除：0-否 1-是 */
    private Integer deleted;
}
