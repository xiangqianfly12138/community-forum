package com.haohao.entity.po;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 点赞实体类
 *
 * @author haohao
 */
@Data
public class ForumLike implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 目标ID（帖子ID或评论ID） */
    private Long targetId;

    /** 目标类型：1-帖子 2-评论 */
    private Integer targetType;

    /** 创建时间 */
    private LocalDateTime createTime;
}
