package com.haohao.entity.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通知VO
 *
 * @author haohao
 */
@Data
public class NotificationVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 通知ID */
    private Long id;

    /** 通知类型：1-点赞 2-评论 3-回复 4-收藏 5-系统通知 */
    private Integer type;

    /** 通知类型名称 */
    private String typeName;

    /** 触发用户ID */
    private Long fromUserId;

    /** 触发用户昵称 */
    private String fromUserNickname;

    /** 触发用户头像 */
    private String fromUserAvatar;

    /** 关联内容ID */
    private Long targetId;

    /** 关联内容类型：1-帖子 2-评论 */
    private Integer targetType;

    /** 关联帖子ID（评论场景用于锚定帖子） */
    private Long targetPostId;

    /** 关联帖子标题（帖子或评论所在帖子标题） */
    private String targetPostTitle;

    /** 关联父评论ID（子评论通知用于自动展开） */
    private Long targetParentId;

    /** 关联内容标题/内容 */
    private String targetContent;

    /** 通知内容 */
    private String content;

    /** 是否已读：0-未读 1-已读 */
    private Integer isRead;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 发送方式：1-广播（除超管） 2-单发 */
    private Integer sendType;

    /** 目标用户ID（单发时） */
    private Long targetUserId;

    /** 目标用户昵称（单发时） */
    private String targetUserNickname;
}
