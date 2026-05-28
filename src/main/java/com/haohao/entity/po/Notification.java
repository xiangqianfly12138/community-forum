package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通知实体类
 *
 * @author haohao
 */
@Data
public class Notification implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 通知ID */
    private Long id;

    /** 接收用户ID */
    private Long userId;

    /** 通知类型：1-点赞 2-评论 3-回复 4-收藏 5-系统通知 */
    private Integer type;

    /** 触发用户ID */
    private Long fromUserId;

    /** 关联内容ID（帖子ID或评论ID） */
    private Long targetId;

    /** 关联内容类型：1-帖子 2-评论 */
    private Integer targetType;

    /** 通知内容 */
    private String content;

    /** 是否已读：0-未读 1-已读 */
    private Integer isRead;

    /** 创建时间 */
    private LocalDateTime createTime;
}
