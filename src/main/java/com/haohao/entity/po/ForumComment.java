package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评论实体类
 *
 * @author haohao
 */
@Data
public class ForumComment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 评论ID */
    private Long id;

    /** 帖子ID */
    private Long postId;

    /** 评论用户ID */
    private Long userId;

    /** 父评论ID（0表示一级评论） */
    private Long parentId;

    /** 回复的用户ID */
    private Long replyUserId;

    /** 评论内容 */
    private String content;

    /** 点赞数 */
    private Integer likeCount;

    /** 评论IP */
    private String ip;

    /** 审核状态：0-待审核 1-审核通过 2-审核不通过 */
    private Integer auditStatus;

    /** 状态：0-隐藏 1-正常 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 是否删除：0-否 1-是 */
    private Integer deleted;
}
