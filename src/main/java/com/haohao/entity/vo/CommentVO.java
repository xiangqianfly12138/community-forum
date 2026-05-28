package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论VO
 *
 * @author haohao
 */
@Data
public class CommentVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 评论ID */
    private Long id;

    /** 帖子ID */
    private Long postId;

    /** 帖子标题 */
    private String postTitle;

    /** 审核状态 */
    private Integer auditStatus;

    /** 评论用户ID */
    private Long userId;

    /** 评论用户昵称 */
    private String nickname;

    /** 评论用户头像 */
    private String avatar;

    /** 父评论ID */
    private Long parentId;

    /** 回复的用户ID */
    private Long replyUserId;

    /** 回复的用户昵称 */
    private String replyNickname;

    /** 评论内容 */
    private String content;

    /** 点赞数 */
    private Integer likeCount;

    /** 评论IP */
    private String ip;

    /** IP归属地 */
    private String ipLocation;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 当前用户是否已点赞 */
    private Boolean liked;

    /** 子评论数量 */
    private Integer replyCount;

    /** 子评论列表（二级评论） */
    private List<CommentVO> children;
}
