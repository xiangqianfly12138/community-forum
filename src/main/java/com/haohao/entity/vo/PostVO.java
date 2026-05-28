package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子详情VO
 *
 * @author haohao
 */
@Data
public class PostVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 帖子ID */
    private Long id;

    /** 板块ID */
    private Long sectionId;

    /** 板块名称 */
    private String sectionName;

    /** 作者ID */
    private Long userId;

    /** 作者用户名 */
    private String username;

    /** 作者昵称 */
    private String nickname;

    /** 作者头像 */
    private String avatar;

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

    /** 是否置顶 */
    private Integer isTop;

    /** 是否精华 */
    private Integer isEssence;

    /** 审核状态 */
    private Integer auditStatus;

    /** 状态 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime publishTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 当前用户是否已点赞 */
    private Boolean liked;

    /** 当前用户是否已收藏 */
    private Boolean collected;
}
